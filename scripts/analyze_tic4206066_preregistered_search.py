#!/usr/bin/env python3
"""Run the preregistered target-only 0.5--20 d search for TIC 4206066.

This is the target statistic only. It does not run or approximate the matched-star
null ensemble, and it cannot produce a candidate FAP. The precise processing lock
is documented in docs/research/tic4206066-followup-protocol.md.
"""
from __future__ import annotations

import hashlib
import json
import subprocess
from importlib.metadata import version
from pathlib import Path

import numpy as np
from astropy import __version__ as astropy_version
from astropy.io import fits
from astropy.timeseries import BoxLeastSquares
import scipy

from skytrack.robustness import _sde, bls_period_grid, detrend_flux

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/tic4206066"
OUT = DATA / "preregistered-search-results.json"
PERIOD_MIN, PERIOD_MAX = 0.5, 20.0
DURATION_MIN, DURATION_MAX, N_DURATIONS = 0.035, 0.080, 10
OVERSAMPLE = 4.0
WINDOW_DAYS = 1.0
PRODUCTS = (
    ("S06", "hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits", "PDCSAP_FLUX"),
    ("S32", "hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits", "PDCSAP_FLUX"),
    ("S98", "hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits", "DET_FLUX"),
)


def _sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def _load_product(sector: str, filename: str, flux_col: str):
    path = DATA / filename
    if not path.exists():
        raise FileNotFoundError(f"Missing pinned input {path}; run scripts/download_tic4206066_data.sh")
    with fits.open(path, memmap=False) as hdul:
        primary = hdul[0].header
        hdu = next(h for h in hdul if getattr(h.data, "dtype", None) is not None
                   and h.data.dtype.names and "TIME" in h.data.dtype.names)
        table = hdu.data
        names = {name.upper(): name for name in table.dtype.names}
        required = {"TIME", "QUALITY", flux_col}
        missing = required - names.keys()
        if missing:
            raise ValueError(f"{filename} missing FITS columns: {sorted(missing)}")
        err_col = names.get(flux_col + "_ERR")
        if err_col is None:
            raise ValueError(f"{filename} lacks {flux_col}_ERR; locked protocol requires the product error column")
        t = np.asarray(table[names["TIME"]], float)
        f = np.asarray(table[names[flux_col]], float)
        e = np.asarray(table[err_col], float)
        q = np.asarray(table[names["QUALITY"]], np.int64)
        valid = np.isfinite(t) & np.isfinite(f) & (f > 0) & np.isfinite(e) & (e > 0) & (q == 0)
        t, f, e = t[valid], f[valid], e[valid]
        order = np.argsort(t, kind="stable")
        t, f, e = t[order], f[order], e[order]
        if t.size < 5:
            raise ValueError(f"{filename} has fewer than 5 valid rows")
        baseline = float(np.median(f))
        f, e = f / baseline, e / baseline
        flat, ferr, trend = detrend_flux(
            t, f, e, method="biweight", window_days=WINDOW_DAYS, mask=None,
        )
        meta = {
            "sector": sector,
            "filename": filename,
            "sha256": _sha256(path),
            "flux_column": flux_col,
            "flux_error_column": err_col,
            "rows_total": int(len(table)),
            "quality_zero_finite_positive_rows": int(t.size),
            "time_min_btjd": float(t.min()),
            "time_max_btjd": float(t.max()),
            "cadence_median_days": float(np.median(np.diff(t))),
            "sector_header": primary.get("SECTOR", hdu.header.get("SECTOR")),
            "camera": primary.get("CAMERA", hdu.header.get("CAMERA")),
            "ccd": primary.get("CCD", hdu.header.get("CCD")),
            "crowdsap": hdu.header.get("CROWDSAP"),
            "flfrcsap": hdu.header.get("FLFRCSAP"),
            "normalization_median_raw_flux": baseline,
            "detrending": "Wotan biweight, 1.0 d, no transit masks, no binning",
            "trend_min": float(np.nanmin(trend)),
            "trend_max": float(np.nanmax(trend)),
        }
    return (t, flat, ferr), meta


def _coverage(time: np.ndarray, period: float, epoch: float, duration: float) -> dict:
    first = int(np.floor((time.min() - epoch) / period)) - 1
    last = int(np.ceil((time.max() - epoch) / period)) + 1
    cycles = np.arange(first, last + 1, dtype=int)
    centers = epoch + cycles * period
    overlap = (centers + duration / 2 >= time.min()) & (centers - duration / 2 <= time.max())
    centers, cycles = centers[overlap], cycles[overlap]
    point_counts = np.array([np.count_nonzero(np.abs(time - c) <= duration / 2) for c in centers])
    diffs = np.diff(time)
    cadence = float(np.median(diffs[diffs > 0]))
    gap_pairs = np.flatnonzero(diffs > 3 * cadence)
    gap_touches = []
    for c in centers:
        left, right = c - duration / 2, c + duration / 2
        gap_touches.append(bool(np.any((time[gap_pairs] <= right) & (time[gap_pairs + 1] >= left))))
    return {
        "events_overlapping_sector_time_range": int(len(centers)),
        "events_with_in_transit_cadences": int(np.count_nonzero(point_counts)),
        "total_in_transit_cadences": int(point_counts.sum()),
        "events_with_zero_in_transit_cadences": int(np.count_nonzero(point_counts == 0)),
        "events_overlapping_detected_gap": int(np.count_nonzero(gap_touches)),
        "events_overlapping_sector_edge": int(np.count_nonzero(
            (centers - duration / 2 < time.min()) | (centers + duration / 2 > time.max()))),
        "cycle_point_counts": [
            {"cycle": int(cy), "center_btjd": float(c), "in_transit_points": int(n),
             "touches_gap": bool(g)}
            for cy, c, n, g in zip(cycles, centers, point_counts, gap_touches)
        ],
    }


def run() -> dict:
    products, metadata = [], []
    for sector, filename, flux_col in PRODUCTS:
        curve, meta = _load_product(sector, filename, flux_col)
        products.append(curve)
        metadata.append(meta)
    time = np.concatenate([p[0] for p in products])
    flux = np.concatenate([p[1] for p in products])
    error = np.concatenate([p[2] for p in products])
    order = np.argsort(time, kind="stable")
    time, flux, error = time[order], flux[order], error[order]
    unique = np.concatenate(([True], np.diff(time) > 1e-8))
    time, flux, error = time[unique], flux[unique], error[unique]
    baseline = float(time.max() - time.min())
    periods = bls_period_grid(
        baseline_days=baseline, period_min=PERIOD_MIN, period_max=PERIOD_MAX,
        duration=DURATION_MIN, oversample=OVERSAMPLE, max_trials=1_500_000,
    )
    durations = np.geomspace(DURATION_MIN, DURATION_MAX, N_DURATIONS)
    model = BoxLeastSquares(time, flux, dy=error)
    power = model.power(periods, durations)
    best_power_i = int(np.nanargmax(power.power))
    max_sde = float(_sde(power.power))
    best_period = float(power.period[best_power_i])
    best_duration = float(power.duration[best_power_i])
    best_epoch = float(power.transit_time[best_power_i])
    per_sector_coverage = {}
    all_counts = 0
    all_points = 0
    for (sector, _, _), (st, _, _) in zip(PRODUCTS, products):
        coverage = _coverage(st, best_period, best_epoch, best_duration)
        per_sector_coverage[sector] = coverage
        all_counts += coverage["events_with_in_transit_cadences"]
        all_points += coverage["total_in_transit_cadences"]
    return {
        "target": "TIC 4206066",
        "analysis_status": "target-only preregistered broad-search statistic; empirical null/control comparison not performed",
        "analysis_source_commit": subprocess.run(
            ["git", "rev-parse", "HEAD"], cwd=ROOT, check=True, capture_output=True, text=True
        ).stdout.strip(),
        "protocol": "docs/research/tic4206066-followup-protocol.md; target-search implementation lock",
        "runtime_versions": {"python": __import__("sys").version.split()[0], "numpy": np.__version__,
                             "astropy": astropy_version, "scipy": scipy.__version__, "wotan": version("wotan")},
        "inputs": metadata,
        "processing": {
            "quality_filter": "finite TIME, positive finite flux/error, QUALITY == 0",
            "normalization": "per input light curve median",
            "detrending": "Wotan biweight, window_length=1.0 day, no transit masks",
            "time_binning": "none",
            "sectors_kept_separate_until_detrended": True,
            "unique_merged_cadences": int(time.size),
        },
        "search_grid": {
            "period_range_days": [PERIOD_MIN, PERIOD_MAX],
            "period_count": int(periods.size),
            "period_grid": "geometric; delta(log P) <= 0.035/(4*T)",
            "duration_grid_days": durations.tolist(),
            "time_baseline_days": baseline,
            "bls_method": "Astropy BoxLeastSquares.power default fast method (oversample=10); per-period best duration",
            "sde_definition": "skytrack.robustness._sde over the full period-power vector",
        },
        "maximum": {
            "period_days": best_period,
            "duration_days_returned_by_astropy": best_duration,
            "duration_outside_trial_grid": bool(best_duration < durations.min() or best_duration > durations.max()),
            "astropy_duration_caveat": "Astropy fast method may return an effective duration slightly outside the literal trial duration bounds; treat this parameter as returned by the fast implementation, not as proof that the exact boundary was explicitly on the supplied grid.",
            "transit_time_btjd": best_epoch,
            "power": float(power.power[best_power_i]),
            "sde_over_full_search": max_sde,
            "depth_ppm": float(power.depth[best_power_i] * 1e6),
            "depth_error_formal_ppm": float(power.depth_err[best_power_i] * 1e6),
            "meets_preregistered_event_count_rule": bool(all_counts >= 2 and all_points >= 3),
            "pooled_events_with_points_across_sectors": int(all_counts),
            "pooled_in_transit_cadences": int(all_points),
            "per_sector_event_coverage": per_sector_coverage,
        },
        "null_status": {
            "matched_control_stars_processed": 0,
            "bootstrap_realizations": 0,
            "reason": "No matched control-star raw FITS products are present in the repository or available from the configured GitHub-only source mirror; direct MAST archive access is unavailable in this execution environment. The preregistered protocol requires halting null calibration rather than substituting a target-only null.",
            "fap_or_p_value": None,
        },
        "interpretation": "Target-only exploratory statistic. Not a discovery, validation, p-value, or FAP; no null calibration was performed.",
    }


if __name__ == "__main__":
    result = run()
    OUT.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(f"Saved {OUT.relative_to(ROOT)}")
