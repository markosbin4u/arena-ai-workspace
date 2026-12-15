#!/usr/bin/env python3
"""Leave-one-TESS-sector-out check for the published TIC 4206066 signal.

This is a targeted reproduction, not a blind discovery: the period window and duration
range are deliberately centered on a previously published candidate.
"""
from __future__ import annotations

import json
from pathlib import Path

import numpy as np
from astropy.timeseries import BoxLeastSquares

from skytrack.transit import _load_curve

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/tic4206066"
FILES = {
    "S06": DATA / "hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits",
    "S32": DATA / "hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits",
    "S98": DATA / "hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits",
}
PERIODS = np.linspace(3.10, 3.27, 12000)
DURATIONS = np.array([0.05, 0.08, 0.10, 0.12, 0.15])
BIN_DAYS = 10 / 1440


def combine(names: list[str]) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    curves = [_load_curve(FILES[name]) for name in names]
    time = np.concatenate([curve[0] for curve in curves])
    flux = np.concatenate([curve[1] for curve in curves])
    error = np.concatenate([curve[2] for curve in curves])
    order = np.argsort(time)
    time, flux, error = time[order], flux[order], error[order]
    bin_id = np.floor((time - time[0]) / BIN_DAYS).astype(np.int64)
    _, inverse = np.unique(bin_id, return_inverse=True)
    counts = np.bincount(inverse)
    return (
        np.bincount(inverse, weights=time) / counts,
        np.bincount(inverse, weights=flux) / counts,
        np.sqrt(np.bincount(inverse, weights=error**2)) / counts,
    )


def run() -> dict:
    results = {
        "note": "Targeted leave-one-sector-out recovery; not a blind search or planet confirmation.",
        "period_window_days": [3.10, 3.27],
        "bin_minutes": 10,
        "sectors": {},
    }
    names = list(FILES)
    for held_out in names:
        training_names = [name for name in names if name != held_out]
        train_time, train_flux, train_error = combine(training_names)
        train_model = BoxLeastSquares(train_time, train_flux, dy=train_error)
        periodogram = train_model.power(PERIODS, duration=DURATIONS)
        best = int(np.nanargmax(periodogram.power))
        coarse_period = float(periodogram.period[best])
        fine_periods = np.linspace(coarse_period - 0.00015, coarse_period + 0.00015, 2001)
        refined = train_model.power(fine_periods, duration=DURATIONS)
        best = int(np.nanargmax(refined.power))
        period = float(refined.period[best])
        duration = float(refined.duration[best])
        epoch = float(refined.transit_time[best])

        test_time, test_flux, test_error = combine([held_out])
        stats = BoxLeastSquares(test_time, test_flux, dy=test_error).compute_stats(period, duration, epoch)
        depth, depth_err = (float(x) for x in stats["depth"])
        coverage = np.asarray(stats["per_transit_count"], dtype=int)
        results["sectors"][held_out] = {
            "trained_on": training_names,
            "training_period_days": period,
            "training_duration_days": duration,
            "training_epoch_btjd": epoch,
            "heldout_depth_ppm": depth * 1e6,
            "heldout_depth_error_ppm": depth_err * 1e6,
            "heldout_depth_snr": depth / depth_err if depth_err > 0 else None,
            "covered_predicted_transits": int(np.count_nonzero(coverage)),
            "predicted_transit_windows": int(len(coverage)),
        }
    return results


if __name__ == "__main__":
    output = run()
    path = DATA / "leave-one-sector-out.json"
    path.write_text(json.dumps(output, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(output, indent=2))
    print(f"Saved {path.relative_to(ROOT)}")
