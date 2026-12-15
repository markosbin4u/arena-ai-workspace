from __future__ import annotations

import json
from pathlib import Path
from typing import Sequence

import numpy as np
from astropy.io import fits
from astropy.timeseries import BoxLeastSquares
from scipy.ndimage import median_filter


def _load_curve(path: Path) -> tuple[np.ndarray, np.ndarray, np.ndarray, dict]:
    with fits.open(path, memmap=False) as hdul:
        table_hdu = next((h for h in hdul if getattr(h, "data", None) is not None and getattr(h.data, "dtype", None) is not None and h.data.dtype.names), None)
        if table_hdu is None:
            raise ValueError(f"no table data found in {path}")
        columns = {name.upper(): name for name in table_hdu.data.dtype.names}
        flux_name = next((name for name in ("PDCSAP_FLUX", "DET_FLUX", "SAP_FLUX") if name in columns), None)
        if "TIME" not in columns or flux_name is None:
            raise ValueError(f"{path} must contain TIME and one of PDCSAP_FLUX, DET_FLUX, or SAP_FLUX; found {', '.join(columns)}")
        error_name = next((name for name in (f"{flux_name}_ERR", "PDCSAP_FLUX_ERR", "DET_FLUX_ERR", "SAP_FLUX_ERR") if name in columns), None)
        time = np.asarray(table_hdu.data[columns["TIME"]], dtype=float)
        flux = np.asarray(table_hdu.data[columns[flux_name]], dtype=float)
        flux_err = np.asarray(table_hdu.data[columns[error_name]], dtype=float) if error_name else np.full_like(flux, np.nan)
        quality = np.asarray(table_hdu.data[columns["QUALITY"]], dtype=int) if "QUALITY" in columns else np.zeros_like(time, dtype=int)
        time_system = str(table_hdu.header.get("TIMESYS", "unknown"))
        time_unit = str(table_hdu.header.get("TIMEUNIT", "day"))

    valid = np.isfinite(time) & np.isfinite(flux) & (flux > 0) & (quality == 0)
    if np.isfinite(flux_err).any():
        valid &= np.isfinite(flux_err) & (flux_err > 0)
    time, flux, flux_err = time[valid], flux[valid], flux_err[valid]
    if len(time) < 100:
        raise ValueError(f"{path}: only {len(time)} usable cadences; need at least 100")

    order = np.argsort(time)
    time, flux, flux_err = time[order], flux[order], flux_err[order]
    median_flux = float(np.median(flux))
    normalized = flux / median_flux
    if np.isfinite(flux_err).any():
        error = flux_err / median_flux
    else:
        scatter = 1.4826 * float(np.median(np.abs(normalized - np.median(normalized))))
        error = np.full_like(normalized, max(scatter, np.finfo(float).eps))

    # PDCSAP is already corrected for long-term systematics. For QLP DET_FLUX or
    # raw SAP_FLUX, divide out a one-day running median, separately across cadence gaps.
    if flux_name != "PDCSAP_FLUX":
        differences = np.diff(time)
        positive_differences = differences[differences > 0]
        if len(positive_differences):
            cadence_estimate = float(np.median(positive_differences))
            window = max(5, int(round(1.0 / cadence_estimate)))
            if window % 2 == 0:
                window += 1
            split_points = np.flatnonzero(differences > 3 * cadence_estimate) + 1
            for indices in np.split(np.arange(len(time)), split_points):
                if len(indices) < 7:
                    continue
                local_window = min(window, len(indices) if len(indices) % 2 else len(indices) - 1)
                if local_window < 5:
                    continue
                trend = median_filter(normalized[indices], size=local_window, mode="nearest")
                trend = np.where(np.isfinite(trend) & (trend > 0), trend, 1.0)
                normalized[indices] /= trend
                error[indices] /= trend

    return time, normalized, error, {
        "path": str(path),
        "usable_cadences": int(len(time)),
        "time_system": time_system,
        "time_unit": time_unit,
        "flux_column": flux_name,
    }


def search_transits(
    fits_path: Path | Sequence[Path],
    *,
    min_period: float = 0.5,
    max_period: float = 15.0,
    frequency_factor: float = 1.0,
    bin_minutes: float = 10.0,
) -> dict:
    """Run a Box Least Squares transit search on one or more TESS/Kepler light curves.

    This is a screening tool: BLS periodic dips are transit-like signals, not proof of a planet.
    Multiple sectors are normalized separately then combined on their common time system.
    """
    if not (0 < min_period < max_period):
        raise ValueError("require 0 < min_period < max_period")
    if frequency_factor <= 0:
        raise ValueError("frequency_factor must be positive")
    if bin_minutes < 0:
        raise ValueError("bin_minutes must be zero (off) or positive")
    paths = [Path(fits_path)] if isinstance(fits_path, (str, Path)) else [Path(p) for p in fits_path]
    if not paths:
        raise ValueError("at least one light-curve FITS file is required")

    loaded = [_load_curve(path) for path in paths]
    systems = {meta["time_system"] for _, _, _, meta in loaded}
    if len(systems) > 1:
        raise ValueError(f"light curves use different time systems: {', '.join(sorted(systems))}")
    time = np.concatenate([item[0] for item in loaded])
    normalized = np.concatenate([item[1] for item in loaded])
    error = np.concatenate([item[2] for item in loaded])
    order = np.argsort(time)
    time, normalized, error = time[order], normalized[order], error[order]
    # Repeated timestamps can occur in overlapping sector products; retain one sample.
    unique = np.concatenate(([True], np.diff(time) > 1e-8))
    time, normalized, error = time[unique], normalized[unique], error[unique]
    raw_cadences = len(time)
    if len(time) < 100:
        raise ValueError("fewer than 100 usable cadences after combining inputs")
    if bin_minutes > 0:
        width = bin_minutes / 1440.0
        bin_ids = np.floor((time - time[0]) / width).astype(np.int64)
        _, inverse = np.unique(bin_ids, return_inverse=True)
        bin_counts = np.bincount(inverse)
        time = np.bincount(inverse, weights=time) / bin_counts
        normalized = np.bincount(inverse, weights=normalized) / bin_counts
        error = np.sqrt(np.bincount(inverse, weights=error ** 2)) / bin_counts

    span = float(time[-1] - time[0])
    if span < 2 * min_period:
        raise ValueError("time baseline is too short for the requested minimum period")
    cadence = float(np.median(np.diff(time)[np.diff(time) > 0]))
    min_duration = max(2 * cadence, 0.02)
    max_duration = min(0.25, max(min_duration * 1.5, 0.18))
    durations = np.unique(np.concatenate((
        np.linspace(min_duration, max_duration, 9),
        np.array([min_duration, min(max_duration, 0.12)]),
    )))
    durations = durations[(durations > 0) & (durations < min_period / 2)]
    if not len(durations):
        raise ValueError("could not construct transit durations for this cadence and period range")

    # Use an explicit bounded grid rather than autopower's potentially enormous
    # multi-year grid. This spacing keeps the accumulated transit-time drift below
    # roughly one trial transit duration; users can refine a promising period later.
    required_points = int(np.ceil(
        (max_period - min_period) * span
        / (min_duration * min_period * frequency_factor)
    )) + 1
    grid_points = min(max(required_points, 200), 30000)
    periods = np.linspace(min_period, max_period, grid_points)
    model = BoxLeastSquares(time, normalized, dy=error)
    periodogram = model.power(periods, duration=durations)
    best = int(np.nanargmax(periodogram.power))
    depth = float(periodogram.depth[best])
    depth_err = float(periodogram.depth_err[best])
    metadata = [item[3] for item in loaded]
    return {
        "files": [item["path"] for item in metadata],
        "usable_cadences": int(raw_cadences),
        "fit_points": int(len(time)),
        "bin_minutes": bin_minutes,
        "time_span_days": span,
        "time_system": next(iter(systems)),
        "time_unit": metadata[0]["time_unit"],
        "flux_columns": sorted({item["flux_column"] for item in metadata}),
        "period_days": float(periodogram.period[best]),
        "transit_epoch": float(periodogram.transit_time[best]),
        "duration_days": float(periodogram.duration[best]),
        "depth_fraction": depth,
        "depth_ppm": depth * 1e6,
        "depth_snr": depth / depth_err if depth_err > 0 else None,
        "bls_power": float(periodogram.power[best]),
        "period_search_days": [min_period, max_period],
        "candidate_type": "periodic transit-like signal; requires independent validation",
    }


def write_result(path: Path, result: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
