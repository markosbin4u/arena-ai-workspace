#!/usr/bin/env python3
"""Exploratory timing refinement for the TOI-270 d positive-control data.

The search window/step and model are fixed in the preregistered addendum. This
is not a discovery, a calibrated FAP, or a replacement for a global transit fit.
"""
from __future__ import annotations

import json
import subprocess
import warnings
from pathlib import Path

import numpy as np

try:
    from .analyze_toi270d_positive_control import DATA, EPHEMERIDES, FILES, _read_product
except ImportError:  # direct script execution from the scripts/ directory
    from analyze_toi270d_positive_control import DATA, EPHEMERIDES, FILES, _read_product
from skytrack.robustness import detrend_flux, transit_mask

ROOT = Path(__file__).resolve().parents[1]
OUT = DATA / "event-time-results.json"
OFFSET_D = 0.10
STEP_D = 0.0005
LOCAL_HALF_D = 0.35
MIN_IN, MIN_OUT = 4, 20


def _weighted_mean(values: np.ndarray, errors: np.ndarray) -> tuple[float, float]:
    weights = 1.0 / errors**2
    return float(np.sum(weights * values) / np.sum(weights)), float(np.sqrt(1.0 / np.sum(weights)))


def _fit_event(time: np.ndarray, flux: np.ndarray, error: np.ndarray, predicted: float, cycle: int) -> dict:
    p, epoch, duration = EPHEMERIDES["d"]
    local = np.abs(time - predicted) <= LOCAL_HALF_D
    b_mask = transit_mask(time, *EPHEMERIDES["b"], margin=EPHEMERIDES["b"][2])
    c_mask = transit_mask(time, *EPHEMERIDES["c"], margin=EPHEMERIDES["c"][2])
    d_mask = transit_mask(time, p, epoch, duration, margin=duration)
    baseline_candidates = local & ~b_mask & ~c_mask & ~d_mask
    if np.count_nonzero(baseline_candidates) < MIN_OUT:
        return {"cycle": cycle, "predicted_center_btjd": float(predicted),
                "status": "insufficient_local_baseline", "n_local": int(baseline_candidates.sum())}

    epochs = predicted + np.arange(-int(OFFSET_D / STEP_D), int(OFFSET_D / STEP_D) + 1) * STEP_D
    rows = []
    for center in epochs:
        in_event = np.abs(time - center) <= duration / 2
        out_event = baseline_candidates & ~in_event
        ni, no = int(in_event.sum()), int(out_event.sum())
        if ni < MIN_IN or no < MIN_OUT:
            rows.append((center, None, None, None, ni, no))
            continue
        in_mean, in_error = _weighted_mean(flux[in_event], error[in_event])
        out_mean, out_error = _weighted_mean(flux[out_event], error[out_event])
        depth = out_mean - in_mean
        depth_error = float(np.hypot(in_error, out_error))
        score = max(depth, 0.0) ** 2 / depth_error**2 if depth_error > 0 else -np.inf
        rows.append((center, depth, depth_error, score, ni, no))
    valid = [i for i, row in enumerate(rows) if row[3] is not None and np.isfinite(row[3])]
    if not valid:
        return {"cycle": cycle, "predicted_center_btjd": float(predicted),
                "status": "insufficient_in_event_points", "n_local": int(baseline_candidates.sum())}
    best_i = max(valid, key=lambda i: rows[i][3])
    best = rows[best_i]
    # Delta-score <= 1 interval, truncated to the connected region containing the peak.
    threshold = best[3] - 1.0
    left = right = best_i
    while left - 1 in valid and rows[left - 1][3] >= threshold:
        left -= 1
    while right + 1 in valid and rows[right + 1][3] >= threshold:
        right += 1
    timing_error = max(STEP_D / 2, (rows[right][0] - rows[left][0]) / 2)
    return {
        "cycle": cycle,
        "predicted_center_btjd": float(predicted),
        "fitted_center_btjd": float(best[0]),
        "timing_offset_minutes": float((best[0] - predicted) * 1440),
        "timing_error_grid_approx_minutes": float(timing_error * 1440),
        "duration_fixed_hours": duration * 24,
        "depth_ppm": float(best[1] * 1e6),
        "formal_depth_error_ppm": float(best[2] * 1e6),
        "depth_snr_formal": float(best[1] / best[2]) if best[2] > 0 else None,
        "in_event_points": best[4],
        "local_baseline_points": best[5],
        "search_grid_step_days": STEP_D,
        "status": "timing_fit_exploratory",
    }


def run() -> dict:
    events = []
    detrend_warnings = {}
    p, epoch, duration = EPHEMERIDES["d"]
    for sector, filename in FILES:
        curve, _meta = _read_product(DATA / filename, sector)
        t, f, e = curve["time"], curve["flux"], curve["error"]
        bmask = transit_mask(t, *EPHEMERIDES["b"], margin=EPHEMERIDES["b"][2])
        cmask = transit_mask(t, *EPHEMERIDES["c"], margin=EPHEMERIDES["c"][2])
        dmask = transit_mask(t, p, epoch, duration, margin=OFFSET_D + duration / 2)
        with warnings.catch_warnings(record=True) as caught:
            warnings.simplefilter("always")
            flat, ferr, _ = detrend_flux(t, f, e, method="biweight", window_days=1.0,
                                        mask=bmask | cmask | dmask)
        detrend_warnings[str(sector)] = [str(w.message) for w in caught]
        n0 = int(np.floor((t.min() - epoch) / p)) - 1
        n1 = int(np.ceil((t.max() - epoch) / p)) + 1
        for cycle in range(n0, n1 + 1):
            predicted = epoch + cycle * p
            if predicted + duration / 2 < t.min() or predicted - duration / 2 > t.max():
                continue
            result = _fit_event(t, flat, ferr, predicted, cycle)
            result["sector"] = sector
            events.append(result)

    measured = [r for r in events if r["status"] == "timing_fit_exploratory"]
    linear_ephemeris = None
    if len(measured) >= 2:
        n = np.asarray([r["cycle"] for r in measured], float)
        y = np.asarray([r["fitted_center_btjd"] for r in measured], float)
        sig = np.asarray([r["timing_error_grid_approx_minutes"] / 1440 for r in measured], float)
        design = np.column_stack([np.ones(n.size), n])
        weights = 1.0 / sig**2
        covariance = np.linalg.inv(design.T @ (weights[:, None] * design))
        beta = covariance @ design.T @ (weights * y)
        resid = y - design @ beta
        linear_ephemeris = {
            "epoch_cycle_zero_btjd": float(beta[0]),
            "period_days": float(beta[1]),
            "period_error_formal_days": float(np.sqrt(covariance[1, 1])),
            "residual_rms_minutes": float(np.sqrt(np.mean(resid**2)) * 1440),
            "n_events": int(n.size),
            "archive_period_days": p,
            "period_difference_minutes_per_orbit": float((beta[1] - p) * 1440),
            "warning": "Formal weighted line fit to selected event-time maxima; ignores correlated noise and timing-search selection. Exploratory only.",
        }
    commit = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, check=True,
                            capture_output=True, text=True).stdout.strip()
    return {
        "target": "TOI-270 d",
        "status": "exploratory timing test of a confirmed positive-control signal",
        "analysis_source_commit": commit,
        "fixed_archive_ephemeris": {"period_days": p, "epoch_btjd": epoch, "duration_days": duration},
        "fit_protocol": {
            "epoch_search_half_range_days": OFFSET_D,
            "epoch_grid_step_days": STEP_D,
            "duration_fixed_days": duration,
            "local_window_half_width_days": LOCAL_HALF_D,
            "minimum_in_event_points": MIN_IN,
            "minimum_local_baseline_points": MIN_OUT,
            "detrending": "1-day biweight; mask known b/c windows and d windows expanded for the epoch search",
        },
        "events": events,
        "linear_ephemeris": linear_ephemeris,
        "detrending_warnings": detrend_warnings,
        "limitations": [
            "The timing fit was motivated by a prior fixed-ephemeris/BLS discrepancy and is post hoc.",
            "Transit shape is a fixed-duration box; no limb-darkening model or red-noise likelihood is used.",
            "The timing grid-max errors are approximate and do not account for selection or correlated noise.",
            "No false-alarm probability or planet-validation claim is made.",
        ],
    }


if __name__ == "__main__":
    result = run()
    OUT.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(f"Saved {OUT.relative_to(ROOT)}")
