#!/usr/bin/env python3
"""Event-level flux and light-curve auxiliary-column audit for TIC 4206066.

This uses only columns in the mirrored light-curve FITS files. It is not TPF
centroid/difference-image vetting, a source-localization test, or a calibrated
significance analysis. The published B ephemeris is held fixed throughout.
"""
from __future__ import annotations

import hashlib
import json
import subprocess
import warnings
from pathlib import Path

import numpy as np
from astropy.io import fits

from skytrack.robustness import detrend_flux

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/tic4206066"
OUT = DATA / "event-level-diagnostics.json"
P_B, E_B, D_B = 11.132745380039134, 4000.8658739613074, 0.045
P_A, E_A, D_A = 3.18278721, 1468.421819, 0.08
LOCAL_HALF_WINDOW_D = 0.5
MIN_IN_EVENT = 2
MIN_LOCAL = 5
FILES = (
    ("S06", "hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits", "PDCSAP_FLUX",
     ("PSF_CENTR1", "PSF_CENTR2", "MOM_CENTR1", "MOM_CENTR2", "POS_CORR1", "POS_CORR2")),
    ("S32", "hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits", "PDCSAP_FLUX",
     ("PSF_CENTR1", "PSF_CENTR2", "MOM_CENTR1", "MOM_CENTR2", "POS_CORR1", "POS_CORR2")),
    ("S98", "hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits", "DET_FLUX",
     ("SAP_X", "SAP_Y", "SAP_BKG")),
)


def _mask(time: np.ndarray, period: float, epoch: float, duration: float, margin: float = 0.0) -> np.ndarray:
    distance = np.abs((time - epoch + period / 2) % period - period / 2)
    return distance <= duration / 2 + margin


def _robust_sigma(values: np.ndarray) -> float | None:
    v = np.asarray(values, float)
    v = v[np.isfinite(v)]
    if v.size < 3:
        return None
    med = np.median(v)
    return float(1.4826 * np.median(np.abs(v - med)))


def _read_product(path: Path, flux_name: str, auxiliary_names: tuple[str, ...]):
    with fits.open(path, memmap=False) as hdul:
        primary = hdul[0].header
        hdu = next(h for h in hdul if getattr(h.data, "dtype", None) is not None
                   and h.data.dtype.names and "TIME" in h.data.dtype.names)
        table = hdu.data
        names = {n.upper(): n for n in table.dtype.names}
        required = {"TIME", "QUALITY", flux_name}
        if not required.issubset(names):
            raise ValueError(f"{path.name} missing required columns {sorted(required - set(names))}")
        raw = {"TIME": np.asarray(table[names["TIME"]], float),
               "QUALITY": np.asarray(table[names["QUALITY"]], np.int64),
               "FLUX": np.asarray(table[names[flux_name]], float)}
        err_name = names.get(flux_name + "_ERR")
        raw["ERROR"] = np.asarray(table[err_name], float) if err_name else np.full(raw["FLUX"].shape, np.nan)
        units = {}
        for col in auxiliary_names:
            if col in names:
                raw[col] = np.asarray(table[names[col]], float)
                units[col] = hdu.columns[names[col]].unit
    valid = (np.isfinite(raw["TIME"]) & np.isfinite(raw["FLUX"]) & (raw["FLUX"] > 0)
             & (raw["QUALITY"] == 0))
    if err_name:
        valid &= np.isfinite(raw["ERROR"]) & (raw["ERROR"] > 0)
    for col in auxiliary_names:
        if col in raw:
            # Keep photometry samples even when an auxiliary centroid is missing;
            # each auxiliary statistic applies its own finite-value filter.
            pass
    order = np.argsort(raw["TIME"][valid], kind="stable")
    selected = {k: v[valid][order] for k, v in raw.items() if k != "QUALITY"}
    med = float(np.median(selected["FLUX"]))
    selected["FLUX"] /= med
    if err_name:
        selected["ERROR"] /= med
    else:
        scatter = _robust_sigma(selected["FLUX"]) or 1e-4
        selected["ERROR"] = np.full(selected["FLUX"].shape, scatter)
    meta = {
        "file": path.name,
        "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
        "sector": primary.get("SECTOR", hdu.header.get("SECTOR")),
        "camera": primary.get("CAMERA", hdu.header.get("CAMERA")),
        "ccd": primary.get("CCD", hdu.header.get("CCD")),
        "flux_column": flux_name,
        "usable_points": int(selected["TIME"].size),
        "auxiliary_columns": {c: {"present": c in selected, "unit": units.get(c)} for c in auxiliary_names},
    }
    return selected, meta


def _event_centers(time: np.ndarray) -> np.ndarray:
    n0 = int(np.floor((time.min() - E_B) / P_B)) - 1
    n1 = int(np.ceil((time.max() - E_B) / P_B)) + 1
    centers = E_B + np.arange(n0, n1 + 1) * P_B
    return centers[(centers + D_B / 2 >= time.min()) & (centers - D_B / 2 <= time.max())]


def _weighted_mean(values: np.ndarray, errors: np.ndarray) -> tuple[float, float]:
    w = 1.0 / errors**2
    return float(np.sum(w * values) / np.sum(w)), float(np.sqrt(1.0 / np.sum(w)))


def analyze_product(name: str, path: Path, flux_name: str, aux_names: tuple[str, ...]) -> dict:
    data, meta = _read_product(path, flux_name, aux_names)
    t, raw_flux, raw_error = data["TIME"], data["FLUX"], data["ERROR"]
    known_event_mask = (_mask(t, P_B, E_B, D_B, margin=0.025)
                        | _mask(t, P_A, E_A, D_A, margin=0.025))
    with warnings.catch_warnings(record=True) as caught:
        warnings.simplefilter("always")
        f, e, _trend = detrend_flux(
            t, raw_flux, raw_error, method="biweight", window_days=1.0,
            mask=known_event_mask,
        )
    detrending_warnings = [str(item.message) for item in caught]
    centers = _event_centers(t)
    rows = []
    for center in centers:
        in_event = np.abs(t - center) <= D_B / 2
        # Parentheses avoid numpy precedence ambiguity and keep only adjacent local controls.
        local = ((np.abs(t - center) <= LOCAL_HALF_WINDOW_D)
                 & (~_mask(t, P_B, E_B, D_B, margin=D_B))
                 & (~_mask(t, P_A, E_A, D_A, margin=D_A)))
        ni, no = int(in_event.sum()), int(local.sum())
        row = {
            "center_btjd": float(center),
            "in_event_points": ni,
            "local_control_points": no,
            "biweight_flux_depth_ppm": None,
            "biweight_flux_formal_error_ppm": None,
            "raw_local_flux_depth_ppm": None,
            "raw_local_flux_formal_error_ppm": None,
            "auxiliary_differences": {},
            "status": "measured" if ni >= MIN_IN_EVENT and no >= MIN_LOCAL else "insufficient_sampling",
        }
        if ni >= MIN_IN_EVENT and no >= MIN_LOCAL:
            out_mean, out_err = _weighted_mean(f[local], e[local])
            in_mean, in_err = _weighted_mean(f[in_event], e[in_event])
            row["biweight_flux_depth_ppm"] = (out_mean - in_mean) * 1e6
            row["biweight_flux_formal_error_ppm"] = float(np.hypot(out_err, in_err) * 1e6)
            raw_out_mean, raw_out_err = _weighted_mean(raw_flux[local], raw_error[local])
            raw_in_mean, raw_in_err = _weighted_mean(raw_flux[in_event], raw_error[in_event])
            row["raw_local_flux_depth_ppm"] = (raw_out_mean - raw_in_mean) * 1e6
            row["raw_local_flux_formal_error_ppm"] = float(np.hypot(raw_out_err, raw_in_err) * 1e6)
        for col in aux_names:
            if col not in data:
                row["auxiliary_differences"][col] = {"status": "column_missing"}
                continue
            values = data[col]
            good_in = in_event & np.isfinite(values)
            good_out = local & np.isfinite(values)
            if np.count_nonzero(good_in) < MIN_IN_EVENT or np.count_nonzero(good_out) < MIN_LOCAL:
                row["auxiliary_differences"][col] = {
                    "status": "insufficient_sampling",
                    "in_points": int(good_in.sum()), "local_points": int(good_out.sum()),
                    "unit": meta["auxiliary_columns"][col]["unit"],
                }
                continue
            in_med, out_med = float(np.median(values[good_in])), float(np.median(values[good_out]))
            row["auxiliary_differences"][col] = {
                "status": "descriptive_only",
                "in_points": int(good_in.sum()), "local_points": int(good_out.sum()),
                "in_minus_local_median": in_med - out_med,
                "local_robust_sigma": _robust_sigma(values[good_out]),
                "unit": meta["auxiliary_columns"][col]["unit"],
            }
        rows.append(row)
    return {"product": meta, "detrending_warnings": detrending_warnings, "events": rows}


def run() -> dict:
    products = {}
    for name, filename, flux, auxiliary in FILES:
        products[name] = analyze_product(name, DATA / filename, flux, auxiliary)
    commit = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, check=True,
                            capture_output=True, text=True).stdout.strip()
    return {
        "target": "TIC 4206066",
        "analysis_source_commit": commit,
        "fixed_ephemeris": {"period_days": P_B, "epoch_btjd": E_B, "duration_days": D_B},
        "local_control_definition": "within +/-0.5 d of each fixed B event; excludes B windows expanded by one B duration and A windows expanded by one A duration",
        "minimum_samples": {"in_event": MIN_IN_EVENT, "local_control": MIN_LOCAL},
        "flux_depth_method": "Reports both 1-day Wotan biweight flux (A/B windows masked by 0.025 d) and raw local-baseline flux, without binning; errors are formal weighted-mean errors and do not include red noise",
        "auxiliary_column_method": "raw selected product values; in-event median minus local comparison median; local robust scatter is descriptive, not an uncertainty on source position",
        "interpretation": "Per-event diagnostics from light-curve auxiliary columns only. Not TPF centroid localization, difference imaging, a calibrated significance test, or planet validation. A missing centroid shift does not prove on-target origin.",
        "products": products,
    }


if __name__ == "__main__":
    result = run()
    OUT.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(f"Saved {OUT.relative_to(ROOT)}")
