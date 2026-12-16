#!/usr/bin/env python3
"""Independent known-planet recovery check using pinned TOI-270 d light curves.

This is a positive control, not a new detection, FAP calculation, or validation.
"""
from __future__ import annotations

import hashlib
import json
import subprocess
from pathlib import Path

import numpy as np
from astropy.io import fits
from astropy.timeseries import BoxLeastSquares

from skytrack.robustness import bls_period_grid, detrend_flux, transit_mask
from skytrack.robustness import _sde

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/toi270d"
OUT = DATA / "positive-control-results.json"
FILES = (
    (3, "tess2018263035959-s0003-0000000259377017-0123-s_lc.fits"),
    (4, "tess2018292075959-s0004-0000000259377017-0124-s_lc.fits"),
    (5, "tess2018319095959-s0005-0000000259377017-0125-s_lc.fits"),
)
# Saved NASA Exoplanet Archive pscomppars values; epochs converted BJD -> BTJD.
EPHEMERIDES = {
    "b": (3.35992, 1461.01464, 1.294 / 24),
    "c": (5.66051, 1463.08056, 1.682 / 24),
    "d": (11.38194, 1469.33823, 2.117 / 24),
}
D_MIN, D_MAX = 0.04, 0.15
N_DURATIONS = 10


def _read_product(path: Path, expected_sector: int) -> tuple[dict, dict]:
    with fits.open(path, memmap=False) as hdul:
        primary = hdul[0].header
        hdu = next(h for h in hdul if getattr(h.data, "dtype", None) is not None
                   and h.data.dtype.names and "TIME" in h.data.dtype.names)
        table = hdu.data
        names = {n.upper(): n for n in table.dtype.names}
        required = {"TIME", "PDCSAP_FLUX", "PDCSAP_FLUX_ERR", "QUALITY"}
        if not required.issubset(names):
            raise ValueError(f"{path.name} missing required columns {sorted(required - set(names))}")
        time = np.asarray(table[names["TIME"]], float)
        flux = np.asarray(table[names["PDCSAP_FLUX"]], float)
        error = np.asarray(table[names["PDCSAP_FLUX_ERR"]], float)
        quality = np.asarray(table[names["QUALITY"]], np.int64)
        valid = (np.isfinite(time) & np.isfinite(flux) & np.isfinite(error)
                 & (flux > 0) & (error > 0) & (quality == 0))
        time, flux, error = time[valid], flux[valid], error[valid]
        order = np.argsort(time, kind="stable")
        time, flux, error = time[order], flux[order], error[order]
        median = float(np.median(flux))
        flux, error = flux / median, error / median
        meta = {
            "file": path.name,
            "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
            "sector": int(primary.get("SECTOR", hdu.header.get("SECTOR", expected_sector))),
            "camera": primary.get("CAMERA", hdu.header.get("CAMERA")),
            "ccd": primary.get("CCD", hdu.header.get("CCD")),
            "tic_id": primary.get("TICID", hdu.header.get("TICID")),
            "crowdsap": hdu.header.get("CROWDSAP"),
            "flfrcsap": hdu.header.get("FLFRCSAP"),
            "quality_zero_points": int(time.size),
            "time_start_btjd": float(time.min()),
            "time_end_btjd": float(time.max()),
            "cadence_days": float(np.median(np.diff(time))),
        }
    if meta["sector"] != expected_sector or meta["tic_id"] != 259377017:
        raise ValueError(f"unexpected target/sector metadata for {path.name}: {meta}")
    return {"time": time, "flux": flux, "error": error}, meta


def _detrend(curve: dict, *, include_d_mask: bool) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    t, f, e = curve["time"], curve["flux"], curve["error"]
    b_mask = transit_mask(t, *EPHEMERIDES["b"])
    c_mask = transit_mask(t, *EPHEMERIDES["c"])
    mask = b_mask | c_mask
    if include_d_mask:
        mask |= transit_mask(t, *EPHEMERIDES["d"])
    flat, flat_error, _ = detrend_flux(
        t, f, e, method="biweight", window_days=1.0, mask=mask,
    )
    return t, flat, flat_error


def _coverage(time: np.ndarray, period: float, epoch: float, duration: float) -> list[dict]:
    n0 = int(np.floor((time.min() - epoch) / period)) - 1
    n1 = int(np.ceil((time.max() - epoch) / period)) + 1
    centers = epoch + np.arange(n0, n1 + 1) * period
    centers = centers[(centers + duration / 2 >= time.min()) & (centers - duration / 2 <= time.max())]
    cadence = float(np.median(np.diff(time)))
    gap_indices = np.flatnonzero(np.diff(time) > 3 * cadence)
    rows = []
    for center in centers:
        inside = np.abs(time - center) <= duration / 2
        lo, hi = center - duration / 2, center + duration / 2
        overlaps_gap = any(time[i] < hi and time[i + 1] > lo for i in gap_indices)
        rows.append({
            "center_btjd": float(center),
            "in_transit_points": int(inside.sum()),
            "overlaps_gap": bool(overlaps_gap),
            "overlaps_sector_edge": bool(lo < time.min() or hi > time.max()),
        })
    return rows


def run() -> dict:
    curves, metadata = {}, []
    for sector, filename in FILES:
        curves[sector], meta = _read_product(DATA / filename, sector)
        metadata.append(meta)

    # Fixed-ephemeris depth diagnostics: all three known planet windows are
    # protected during trend estimation; errors remain formal BLS errors.
    per_sector = []
    all_fixed = []
    for sector, curve in curves.items():
        t, flat, ferr = _detrend(curve, include_d_mask=True)
        d_period, d_epoch, d_duration = EPHEMERIDES["d"]
        stats = BoxLeastSquares(t, flat, dy=ferr).compute_stats(d_period, d_duration, d_epoch)
        depth, depth_error = stats["depth"]
        events = _coverage(t, *EPHEMERIDES["d"])
        per_sector.append({
            "sector": sector,
            "depth_ppm": float(depth * 1e6),
            "formal_depth_error_ppm": float(depth_error * 1e6),
            "coverage": events,
            "covered_events": sum(e["in_transit_points"] > 0 for e in events),
            "expected_events": len(events),
            "in_transit_points": sum(e["in_transit_points"] for e in events),
        })
        all_fixed.append((t, flat, ferr))
    time = np.concatenate([x[0] for x in all_fixed])
    flux = np.concatenate([x[1] for x in all_fixed])
    error = np.concatenate([x[2] for x in all_fixed])
    order = np.argsort(time, kind="stable")
    time, flux, error = time[order], flux[order], error[order]
    d_period, d_epoch, d_duration = EPHEMERIDES["d"]
    depth, depth_error = BoxLeastSquares(time, flux, dy=error).compute_stats(d_period, d_duration, d_epoch)["depth"]

    # Broad recovery diagnostic: b/c transits are excluded from the search input;
    # d is not masked during detrending. This is known-system recovery, not FAP.
    search = [_detrend(curve, include_d_mask=False) for curve in curves.values()]
    st = np.concatenate([x[0] for x in search])
    sf = np.concatenate([x[1] for x in search])
    se = np.concatenate([x[2] for x in search])
    companion = transit_mask(st, *EPHEMERIDES["b"]) | transit_mask(st, *EPHEMERIDES["c"])
    order = np.argsort(st, kind="stable")
    st, sf, se, companion = st[order], sf[order], se[order], companion[order]
    baseline = float(st.max() - st.min())
    periods = bls_period_grid(
        baseline_days=baseline, period_min=0.5, period_max=20.0,
        duration=D_MIN, oversample=4.0, max_trials=150_000,
    )
    durations = np.geomspace(D_MIN, D_MAX, N_DURATIONS)

    def search_result(exclude_companions: bool) -> dict:
        keep = ~companion if exclude_companions else np.ones(companion.shape, dtype=bool)
        pg = BoxLeastSquares(st[keep], sf[keep], dy=se[keep]).power(periods, durations)
        best = int(np.nanargmax(pg.power))
        return {
            "period_range_days": [0.5, 20.0],
            "duration_grid_days": durations.tolist(),
            "period_count": int(periods.size),
            "period_spacing_rule": "geometric; delta(log P) <= d_min/(4*T)",
            "baseline_days": baseline,
            "excluded_known_companion_cadences": int(companion.sum()) if exclude_companions else 0,
            "maximum_period_days": float(pg.period[best]),
            "maximum_duration_days": float(pg.duration[best]),
            "maximum_transit_time_btjd": float(pg.transit_time[best]),
            "maximum_depth_ppm": float(pg.depth[best] * 1e6),
            "maximum_power": float(pg.power[best]),
            "maximum_sde": float(_sde(pg.power)),
            "archive_period_days": EPHEMERIDES["d"][0],
            "is_near_archive_period_within_1_percent": bool(abs(pg.period[best] / EPHEMERIDES["d"][0] - 1) < 0.01),
            "interpretation": "Known-planet recovery diagnostic only; not a blind discovery or FAP.",
        }

    search_result = {
        "companion_windows_excluded": search_result(exclude_companions=True),
        "companion_windows_retained_diagnostic": search_result(exclude_companions=False),
    }
    commit = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, check=True,
                            capture_output=True, text=True).stdout.strip()
    return {
        "target": "TOI-270 d",
        "status": "confirmed planet; positive-control reanalysis only",
        "analysis_source_commit": commit,
        "source_repository_commit": "59c1e3c25270c696d6f106d2e6c29989cd3d91f2",
        "inputs": metadata,
        "archive_ephemerides_btjd": {name: {"period_days": p, "epoch_btjd": e, "duration_days": d}
                                     for name, (p, e, d) in EPHEMERIDES.items()},
        "fixed_d_ephemeris_depth": {
            "period_days": EPHEMERIDES["d"][0], "epoch_btjd": EPHEMERIDES["d"][1],
            "duration_days": EPHEMERIDES["d"][2],
            "depth_ppm": float(depth * 1e6),
            "formal_depth_error_ppm": float(depth_error * 1e6),
            "per_sector": per_sector,
            "uncertainty_note": "Formal BLS error only; no red-noise or model-selection inflation.",
        },
        "broad_bls_recovery": search_result,
        "limitations": [
            "Inputs are MAST-origin products mirrored at a pinned GitHub commit; no fresh direct MAST query was made.",
            "This is a known-planet positive control, not a new discovery or independent validation.",
            "TESS SPOC PDCSAP products can contain residual systematics and use crowding/aperture corrections.",
            "No target-pixel or difference-image reanalysis was performed.",
        ],
    }


if __name__ == "__main__":
    result = run()
    OUT.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(f"Saved {OUT.relative_to(ROOT)}")
