#!/usr/bin/env python3
"""Exploratory detrending and control tests for published TIC 4206066 signal B.

This is deliberately a narrow, post-hoc period-window test (10.9–11.3 d), not
an independent discovery, blind test, preregistered analysis, or validation.
It compares 0.5–2.0 d running-median windows and QLP DET_FLUX/SAP_FLUX while
retaining SPOC PDCSAP_FLUX for S06/S32. Mirrored-flux and phase-offset controls
are diagnostics, not a calibrated false-alarm probability.
"""
from __future__ import annotations

import json
from pathlib import Path
from typing import Any

import numpy as np
from astropy.io import fits
from astropy.timeseries import BoxLeastSquares
from scipy.ndimage import median_filter

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/tic4206066"
OUT = DATA / "secondary-detrended-result.json"
PERIOD_RANGE = (10.9, 11.3)
PUBLISHED_B_PERIOD_D = 11.132745380039134
PUBLISHED_B_EPOCH_BTJD = 4000.8658739613074
BIN_MINUTES = 10.0

FILES = (
    (6, "hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits", "PDCSAP_FLUX"),
    (32, "hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits", "PDCSAP_FLUX"),
)
QLP_FILE = "hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits"


def read_product(path: Path, flux_name: str, trend_window_days: float) -> tuple[np.ndarray, np.ndarray, np.ndarray, int]:
    with fits.open(path, memmap=False) as hdul:
        table = next(hdu.data for hdu in hdul if getattr(hdu, "data", None) is not None
                     and getattr(hdu.data, "dtype", None) is not None
                     and hdu.data.dtype.names)
        cols = {name.upper(): name for name in table.dtype.names}
        if "TIME" not in cols or flux_name not in cols or "QUALITY" not in cols:
            raise ValueError(f"{path.name}: missing TIME, {flux_name}, or QUALITY")
        time = np.asarray(table[cols["TIME"]], dtype=float)
        flux = np.asarray(table[cols[flux_name]], dtype=float)
        err_name = cols.get(flux_name + "_ERR")
        error = np.asarray(table[err_name], dtype=float) if err_name else None
        quality = np.asarray(table[cols["QUALITY"]], dtype=np.int64)

    valid = np.isfinite(time) & np.isfinite(flux) & (flux > 0) & (quality == 0)
    if error is not None:
        valid &= np.isfinite(error) & (error > 0)
    time, flux = time[valid], flux[valid]
    error = error[valid] if error is not None else None
    order = np.argsort(time)
    time, flux = time[order], flux[order]
    if error is not None:
        error = error[order]

    median = float(np.median(flux))
    flux = flux / median
    if error is None:
        scatter = 1.4826 * float(np.median(np.abs(flux - np.median(flux))))
        error = np.full_like(flux, max(scatter, np.finfo(float).eps))
    else:
        error = error / median

    # Apply a running median to PDCSAP and QLP flux for this sensitivity test.
    # Split at large gaps to avoid filtering across sectors/orbits. This simple
    # filter does not mask candidate transits, so attenuation remains possible.
    differences = np.diff(time)
    positive = differences[differences > 0]
    if positive.size:
        cadence = float(np.median(positive))
        window = max(5, int(round(trend_window_days / cadence)))
        if window % 2 == 0:
            window += 1
        splits = np.flatnonzero(differences > 3.0 * cadence) + 1
        for indices in np.split(np.arange(time.size), splits):
            if indices.size < 7:
                continue
            local_window = min(window, indices.size if indices.size % 2 else indices.size - 1)
            if local_window < 5:
                continue
            trend = median_filter(flux[indices], size=local_window, mode="nearest")
            trend = np.where(np.isfinite(trend) & (trend > 0), trend, 1.0)
            flux[indices] /= trend
            error[indices] /= trend

    return time, flux, error, int(time.size)


def bin_curve(time: np.ndarray, flux: np.ndarray, error: np.ndarray) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    width = BIN_MINUTES / 1440.0
    ids = np.floor((time - time.min()) / width).astype(np.int64)
    bins = np.unique(ids)
    bt, bf, be = [], [], []
    for bin_id in bins:
        take = ids == bin_id
        bt.append(float(np.mean(time[take])))
        bf.append(float(np.mean(flux[take])))
        be.append(float(np.sqrt(np.sum(error[take] ** 2)) / take.sum()))
    return np.asarray(bt), np.asarray(bf), np.asarray(be)


def analyse(qlp_flux: str, trend_window_days: float) -> dict[str, Any]:
    curves = []
    sector_curves = []
    per_sector = []
    for sector, filename, flux_name in FILES + ((98, QLP_FILE, qlp_flux),):
        time, flux, error, n_raw = read_product(DATA / filename, flux_name,
                                                trend_window_days=trend_window_days)
        bt, bf, be = bin_curve(time, flux, error)
        curves.append((bt, bf, be))
        sector_curves.append((bt, bf, be))
        per_sector.append({
            "sector": sector,
            "file": filename,
            "flux_column": flux_name,
            "usable_cadences": n_raw,
            "fit_points_after_10min_binning": int(bt.size),
        })

    time = np.concatenate([c[0] for c in curves])
    flux = np.concatenate([c[1] for c in curves])
    error = np.concatenate([c[2] for c in curves])
    order = np.argsort(time)
    time, flux, error = time[order], flux[order], error[order]
    unique = np.concatenate(([True], np.diff(time) > 1e-8))
    time, flux, error = time[unique], flux[unique], error[unique]

    periods = np.linspace(PERIOD_RANGE[0], PERIOD_RANGE[1], 8_000)
    durations = np.linspace(0.035, 0.12, 20)
    model = BoxLeastSquares(time, flux, dy=error)
    coarse = model.power(periods, durations)
    coarse_best = int(np.nanargmax(coarse.power))
    fine_periods = np.linspace(float(coarse.period[coarse_best]) - 0.00015,
                               float(coarse.period[coarse_best]) + 0.00015, 1001)
    pg = model.power(fine_periods, durations)
    best = int(np.nanargmax(pg.power))
    fitted_duration = float(pg.duration[best])

    # Negative controls: mirror the normalized curve around unity and move the
    # fixed published ephemeris to quarter-cycle offsets. These are diagnostics,
    # not null distributions or calibrated false-alarm probabilities.
    mirrored_model = BoxLeastSquares(time, 2.0 - flux, dy=error)
    mirrored = mirrored_model.power(periods, durations)
    mirror_best = int(np.nanargmax(mirrored.power))
    phase_controls = []
    for phase_offset in (0.25, 0.5, 0.75):
        stats = model.compute_stats(
            PUBLISHED_B_PERIOD_D, fitted_duration,
            PUBLISHED_B_EPOCH_BTJD + phase_offset * PUBLISHED_B_PERIOD_D,
        )
        depth, depth_error = stats["depth"]
        phase_controls.append({
            "phase_offset_cycles": phase_offset,
            "depth_ppm": float(depth * 1e6),
            "depth_error_ppm": float(depth_error * 1e6),
        })
    fixed_stats = model.compute_stats(PUBLISHED_B_PERIOD_D, fitted_duration,
                                      PUBLISHED_B_EPOCH_BTJD)
    fixed_depth, fixed_error = fixed_stats["depth"]
    sector_ephemeris_checks = []
    for descriptor, (sector_time, sector_flux, sector_error) in zip(per_sector, sector_curves):
        sector_model = BoxLeastSquares(sector_time, sector_flux, dy=sector_error)
        sector_stats = sector_model.compute_stats(
            PUBLISHED_B_PERIOD_D, fitted_duration, PUBLISHED_B_EPOCH_BTJD
        )
        sector_depth, sector_depth_error = sector_stats["depth"]
        counts = np.asarray(sector_stats["per_transit_count"], dtype=int)
        sector_ephemeris_checks.append({
            "sector": descriptor["sector"],
            "flux_column": descriptor["flux_column"],
            "covered_predicted_transits": int(np.count_nonzero(counts > 0)),
            "predicted_transits_in_baseline": int(counts.size),
            "in_transit_binned_points": int(counts.sum()),
            "depth_ppm": float(sector_depth * 1e6),
            "depth_error_ppm": float(sector_depth_error * 1e6),
        })

    return {
        "period_search_days": list(PERIOD_RANGE),
        "published_B_ephemeris_used_as_context_only": {
            "period_days": PUBLISHED_B_PERIOD_D,
            "epoch_btjd": PUBLISHED_B_EPOCH_BTJD,
        },
        "processing": {
            "spoc_flux": "PDCSAP_FLUX for S06/S32",
            "qlp_flux": qlp_flux,
            "quality_filter": "QUALITY == 0",
            "normalization": "separate per-sector medians",
            "running_median_window_days": trend_window_days,
            "gap_handling": "split at gaps > 3 cadences",
            "transit_masking": "none; filter may attenuate transit shapes",
            "bin_minutes": BIN_MINUTES,
        },
        "usable_cadences": int(sum(row["usable_cadences"] for row in per_sector)),
        "fit_points": int(time.size),
        "sectors": per_sector,
        "strongest_local_BLS_peak": {
            "period_days": float(pg.period[best]),
            "transit_epoch_btjd": float(pg.transit_time[best]),
            "duration_days": fitted_duration,
            "depth_ppm": float(pg.depth[best] * 1e6),
            "depth_snr": float(pg.depth[best] / pg.depth_err[best]),
            "bls_power": float(pg.power[best]),
        },
        "fixed_published_ephemeris_depth": {
            "duration_used_days": fitted_duration,
            "depth_ppm": float(fixed_depth * 1e6),
            "depth_error_ppm": float(fixed_error * 1e6),
        },
        "per_sector_at_published_ephemeris": sector_ephemeris_checks,
        "quarter_phase_controls": phase_controls,
        "mirrored_flux_control": {
            "period_days": float(mirrored.period[mirror_best]),
            "depth_ppm": float(mirrored.depth[mirror_best] * 1e6),
            "depth_snr": float(mirrored.depth[mirror_best] / mirrored.depth_err[mirror_best]),
            "bls_power": float(mirrored.power[mirror_best]),
            "note": "Flux was reflected around unity; useful diagnostic only, not a calibrated null distribution.",
        },
        "warning": "Exploratory post-hoc sensitivity analysis in a literature-informed narrow window. No blind search, no transit masking during detrending, no multiple-trials correction, and no calibrated red-noise false-alarm probability. Not a planet validation or the Sector 110 preregistered test.",
    }


def main() -> None:
    windows = (0.5, 0.75, 1.0, 1.5, 2.0)
    results = {
        "note": "Denoising sensitivity and negative-control diagnostics only; not blind discovery or planet confirmation.",
        "configurations": [
            analyse(flux, window)
            for window in windows
            for flux in ("DET_FLUX", "SAP_FLUX")
        ],
    }
    OUT.write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
    summary = [
        {
            "window_days": c["processing"]["running_median_window_days"],
            "qlp_flux": c["processing"]["qlp_flux"],
            "peak": c["strongest_local_BLS_peak"],
            "mirror_power": c["mirrored_flux_control"]["bls_power"],
            "fixed_ephem_depth": c["fixed_published_ephemeris_depth"],
            "per_sector": c["per_sector_at_published_ephemeris"],
            "phase_controls": c["quarter_phase_controls"],
        }
        for c in results["configurations"]
    ]
    print(json.dumps(summary, indent=2))
    print(f"Saved full results to {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
