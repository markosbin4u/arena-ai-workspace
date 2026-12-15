#!/usr/bin/env python3
"""Exploratory detrending-sensitivity check for the published TIC 4206066 signal B.

This is deliberately a narrow, post-hoc period-window test (10.9–11.3 d), not
an independent discovery, blind test, preregistered analysis, or validation.
It compares QLP DET_FLUX and SAP_FLUX while retaining SPOC PDCSAP_FLUX for S06/S32.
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


def read_product(path: Path, flux_name: str, detrend: bool) -> tuple[np.ndarray, np.ndarray, np.ndarray, int]:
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

    # Apply the same 1-day running median to PDCSAP and QLP flux for this
    # sensitivity test. Split at large gaps to avoid filtering across sectors/orbits.
    if detrend:
        differences = np.diff(time)
        positive = differences[differences > 0]
        if positive.size:
            cadence = float(np.median(positive))
            window = max(5, int(round(1.0 / cadence)))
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


def analyse(qlp_flux: str) -> dict[str, Any]:
    curves = []
    per_sector = []
    for sector, filename, flux_name in FILES + ((98, QLP_FILE, qlp_flux),):
        time, flux, error, n_raw = read_product(DATA / filename, flux_name, detrend=True)
        bt, bf, be = bin_curve(time, flux, error)
        curves.append((bt, bf, be))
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

    periods = np.linspace(PERIOD_RANGE[0], PERIOD_RANGE[1], 15_000)
    durations = np.linspace(0.035, 0.12, 44)
    model = BoxLeastSquares(time, flux, dy=error)
    coarse = model.power(periods, durations)
    coarse_best = int(np.nanargmax(coarse.power))
    fine_periods = np.linspace(float(coarse.period[coarse_best]) - 0.00015,
                               float(coarse.period[coarse_best]) + 0.00015, 2001)
    pg = model.power(fine_periods, durations)
    best = int(np.nanargmax(pg.power))
    return {
        "period_search_days": list(PERIOD_RANGE),
        "published_B_ephemeris_used_as_context_only": {
            "period_days": PUBLISHED_B_PERIOD_D,
            "epoch_btjd": PUBLISHED_B_EPOCH_BTJD,
        },
        "flux_processing": "SPOC PDCSAP for S06/S32; specified QLP flux for S98; quality==0; per-sector median normalization; 1-day running-median flattening split at gaps >3 cadences; arithmetic 10-minute bins",
        "qlp_flux_column": qlp_flux,
        "usable_cadences": int(sum(row["usable_cadences"] for row in per_sector)),
        "fit_points": int(time.size),
        "sectors": per_sector,
        "strongest_local_BLS_peak": {
            "period_days": float(pg.period[best]),
            "transit_epoch_btjd": float(pg.transit_time[best]),
            "duration_days": float(pg.duration[best]),
            "depth_ppm": float(pg.depth[best] * 1e6),
            "depth_snr": float(pg.depth[best] / pg.depth_err[best]),
            "bls_power": float(pg.power[best]),
        },
        "warning": "Exploratory, post-hoc narrow-window analysis. Detrending and period range are not blind or preregistered; no multiple-trials or calibrated red-noise false-alarm correction; not planet validation.",
    }


def main() -> None:
    results = {"note": "Sensitivity check; not a blind discovery, independent confirmation, or the Sector 110 preregistered test.",
               "configurations": [analyse("DET_FLUX"), analyse("SAP_FLUX")]}
    OUT.write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(results, indent=2))
    print(f"Saved {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
