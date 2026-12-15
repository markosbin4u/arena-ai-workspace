#!/usr/bin/env python3
"""Run masked detrending, odd/even/secondary, and injection-recovery checks.

The script deliberately analyses only the available S06/S32/S98 files. It does
not claim Sector 110 coverage and it does not turn injection completeness into a
false-alarm probability. Raw TPF centroid/difference-image vetting is out of scope
until TPF pixels are obtained and localized with an explicit aperture model.
"""
from __future__ import annotations

import json
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
from astropy.io import fits
from astropy.timeseries import BoxLeastSquares

from skytrack.transit import search_tls
from skytrack.robustness import (
    detrend_flux,
    inject_box_transits,
    odd_even_secondary,
    recover_injection,
    transit_mask,
)

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/research/tic4206066"
OUT = DATA / "robustness-results.json"
FIG = ROOT / "docs/assets/tic4206066-detrending-depth-sensitivity.png"
P_A = 3.18278721
E_A = 1468.421819
P_B = 11.132745380039134
E_B = 4000.8658739613074
D_B = 0.045
WINDOWS = (0.5, 0.75, 1.0, 1.5, 2.0)
FILES = (
    ("S06", "hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits", "PDCSAP_FLUX"),
    ("S32", "hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits", "PDCSAP_FLUX"),
    ("S98", "hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits", "DET_FLUX"),
)


def load_curve(path: Path, flux_column: str) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    with fits.open(path, memmap=False) as hdul:
        table = next(hdu.data for hdu in hdul if getattr(hdu, "data", None) is not None
                     and getattr(hdu.data, "dtype", None) is not None and hdu.data.dtype.names)
        cols = {name.upper(): name for name in table.dtype.names}
        if not {"TIME", "QUALITY", flux_column} <= set(cols):
            raise ValueError(f"{path.name} missing TIME, QUALITY, or {flux_column}")
        time = np.asarray(table[cols["TIME"]], dtype=float)
        flux = np.asarray(table[cols[flux_column]], dtype=float)
        err_key = cols.get(flux_column + "_ERR")
        error = np.asarray(table[err_key], dtype=float) if err_key else None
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
    baseline = np.median(flux)
    flux = flux / baseline
    if error is None:
        sigma = 1.4826 * np.median(np.abs(flux - np.median(flux)))
        error = np.full_like(flux, max(float(sigma), 1e-8))
    else:
        error = error / baseline
    return time, flux, error


def bin_curve(time: np.ndarray, flux: np.ndarray, error: np.ndarray, minutes: float = 10) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    ids = np.floor((time - time.min()) / (minutes / 1440)).astype(np.int64)
    _, inverse = np.unique(ids, return_inverse=True)
    counts = np.bincount(inverse)
    return (
        np.bincount(inverse, weights=time) / counts,
        np.bincount(inverse, weights=flux) / counts,
        np.sqrt(np.bincount(inverse, weights=error**2)) / counts,
    )


def merge_curves(curves: list[tuple[np.ndarray, np.ndarray, np.ndarray]]) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    time = np.concatenate([curve[0] for curve in curves])
    flux = np.concatenate([curve[1] for curve in curves])
    error = np.concatenate([curve[2] for curve in curves])
    order = np.argsort(time)
    time, flux, error = time[order], flux[order], error[order]
    unique = np.concatenate(([True], np.diff(time) > 1e-8))
    return time[unique], flux[unique], error[unique]


def detrend_sector_products(
    raw_curves: dict[str, tuple[np.ndarray, np.ndarray, np.ndarray]],
    method: str,
    window: float,
    *,
    mask_period: float = P_B,
    mask_epoch: float = E_B,
    mask_duration: float = D_B,
) -> list[tuple[np.ndarray, np.ndarray, np.ndarray]]:
    flattened = []
    for time, flux, error in raw_curves.values():
        mask = transit_mask(time, mask_period, mask_epoch, mask_duration, margin=0.025)
        flat, flat_error, _ = detrend_flux(
            time, flux, error, method=method, window_days=window, mask=mask,
        )
        flattened.append(bin_curve(time, flat, flat_error))
    return flattened


def detrend_products(
    raw_curves: dict[str, tuple[np.ndarray, np.ndarray, np.ndarray]],
    method: str,
    window: float,
    **kwargs,
) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    return merge_curves(detrend_sector_products(raw_curves, method, window, **kwargs))


def remove_known_candidate_dips(
    raw_curves: dict[str, tuple[np.ndarray, np.ndarray, np.ndarray]],
) -> dict[str, tuple[np.ndarray, np.ndarray, np.ndarray]]:
    """Interpolate across the reported A/B transit windows before blind injections."""
    cleaned = {}
    for name, (time, flux, error) in raw_curves.items():
        existing = transit_mask(time, P_A, E_A, 0.08, margin=0.025)
        existing |= transit_mask(time, P_B, E_B, D_B, margin=0.025)
        good = ~existing
        if np.count_nonzero(good) < 10:
            raise ValueError(f"not enough unmasked samples in {name}")
        residualized = flux.copy()
        residualized[existing] = np.interp(time[existing], time[good], flux[good])
        cleaned[name] = (time, residualized, error)
    return cleaned


def remove_periodic_signal_from_processed(
    curves: list[tuple[np.ndarray, np.ndarray, np.ndarray]],
    period: float,
    epoch: float,
    duration: float,
) -> list[tuple[np.ndarray, np.ndarray, np.ndarray]]:
    output = []
    for time, flux, error in curves:
        event = transit_mask(time, period, epoch, duration, margin=0.025)
        good = ~event
        residualized = flux.copy()
        if np.count_nonzero(good) > 5:
            residualized[event] = np.interp(time[event], time[good], flux[good])
        output.append((time, residualized, error))
    return output


def local_bls_max(time: np.ndarray, flux: np.ndarray, error: np.ndarray) -> tuple[float, float]:
    model = BoxLeastSquares(time, flux, dy=error)
    periods = np.linspace(10.9, 11.3, 401)
    durations = np.array([0.035, 0.045, 0.06, 0.08])
    pg = model.power(periods, duration=durations)
    best = int(np.nanargmax(pg.power))
    return float(pg.power[best]), float(pg.period[best])


def circular_shift_null(
    sector_curves: list[tuple[np.ndarray, np.ndarray, np.ndarray]],
    *,
    realizations: int = 200,
    seed: int = 20261215,
) -> dict:
    """Circular-shift each continuous cadence run to destroy cross-sector phase coherence."""
    rng = np.random.default_rng(seed)
    time, flux, error = merge_curves(sector_curves)
    observed_power, observed_period = local_bls_max(time, flux, error)
    null_maxima = []
    for _ in range(realizations):
        randomized = []
        for st, sf, se in sector_curves:
            differences = np.diff(st)
            positive = differences[differences > 0]
            cadence = float(np.median(positive)) if positive.size else np.inf
            boundaries = np.flatnonzero(differences > 3 * cadence) + 1
            shifted_flux = sf.copy()
            shifted_error = se.copy()
            for indices in np.split(np.arange(len(st)), boundaries):
                if indices.size > 2:
                    offset = int(rng.integers(1, indices.size))
                    shifted_flux[indices] = np.roll(sf[indices], offset)
                    shifted_error[indices] = np.roll(se[indices], offset)
            randomized.append((st, shifted_flux, shifted_error))
        nt, nf, ne = merge_curves(randomized)
        null_maxima.append(local_bls_max(nt, nf, ne)[0])
    exceedances = int(np.count_nonzero(np.asarray(null_maxima) >= observed_power))
    return {
        "null_method": "interpolate over the reported A windows; independently circular-shift flux/error within each continuous cadence run in each sector; then maximum BLS power over 10.9-11.3 d and four durations",
        "null_realizations": realizations,
        "random_seed": seed,
        "observed_maximum_power": observed_power,
        "observed_period_days": observed_period,
        "null_exceedances": exceedances,
        "empirical_shift_null_p_value": (exceedances + 1) / (realizations + 1),
        "interpretation": "Conditional exploratory p-value under this specific shift null only. It is not a calibrated survey-wide FAP, does not account for the post-hoc period window, pipeline uncertainty, or all correlated systematics.",
        "null_maximum_power_quantiles": {
            str(q): float(np.quantile(null_maxima, q)) for q in (0.5, 0.9, 0.95, 0.99)
        },
    }


def depth_at_published_ephemeris(time: np.ndarray, flux: np.ndarray, error: np.ndarray) -> tuple[float, float]:
    model = BoxLeastSquares(time, flux, dy=error)
    depth, uncertainty = model.compute_stats(P_B, D_B, E_B)["depth"]
    return float(depth * 1e6), float(uncertainty * 1e6)


def run() -> dict:
    raw_curves = {
        name: load_curve(DATA / filename, column)
        for name, filename, column in FILES
    }
    rows: list[dict] = []
    all_processed: dict[str, tuple[np.ndarray, np.ndarray, np.ndarray]] = {}
    methods_windows = [("median", x) for x in WINDOWS] + [("biweight", x) for x in WINDOWS] + [("gp", x) for x in (0.5, 1.0, 2.0)]
    for method, window in methods_windows:
        time, flux, error = detrend_products(raw_curves, method, window)
        depth, depth_error = depth_at_published_ephemeris(time, flux, error)
        vetting = odd_even_secondary(time, flux, error, period=P_B, epoch=E_B, duration=D_B)
        rows.append({
            "method": method,
            "window_days": window,
            "published_B_ephemeris_depth_ppm": depth,
            "depth_error_ppm": depth_error,
            "odd_even_secondary_diagnostics": vetting,
            "fit_points": int(len(time)),
            "masking": "predicted published B transit windows with 0.025 d margin",
        })
        all_processed[f"{method}:{window:g}"] = (time, flux, error)

    # End-to-end injections: add transit signals to each unflattened sector input,
    # mask known injected windows during trend fitting, then rerun local BLS.
    injection_rows = []
    injection_base_curves = remove_known_candidate_dips(raw_curves)
    for period in (P_A, 5.0, P_B):
        for depth_ppm in (250, 500, 1000, 1500):
            for phase in (0.13, 0.48, 0.79):
                epochs = [curve[0][0] for curve in injection_base_curves.values() if len(curve[0])]
                epoch = min(epochs) + phase * period
                injected_curves = {}
                for name, (time, flux, error) in injection_base_curves.items():
                    injected = inject_box_transits(
                        time, flux, period=period, epoch=epoch,
                        duration=D_B if period == P_B else 0.08,
                        depth_ppm=depth_ppm,
                    )
                    injected_curves[name] = (time, injected, error)
                duration = D_B if period == P_B else 0.08
                base_time, base_flux, base_error = detrend_products(
                    injection_base_curves, "biweight", 1.0,
                    mask_period=period, mask_epoch=epoch,
                    mask_duration=duration,
                )
                flat_time, flat_flux, flat_error = detrend_products(
                    injected_curves, "biweight", 1.0,
                    mask_period=period, mask_epoch=epoch,
                    mask_duration=duration,
                )
                if not np.allclose(flat_time, base_time):
                    raise RuntimeError("injected and baseline time grids do not match")
                recovery = recover_injection(
                    flat_time, flat_flux, flat_error,
                    period=period, epoch=epoch, duration=duration,
                    depth_ppm=depth_ppm, period_tolerance=0.005,
                    trial_periods=301, baseline_flux=base_flux,
                    already_injected=True,
                )
                recovery.update({"phase_fraction": phase, "detrending": "biweight", "window_days": 1.0})
                injection_rows.append(recovery)

    groups = {}
    for period in (P_A, 5.0, P_B):
        for depth_ppm in (250, 500, 1000, 1500):
            group = [row for row in injection_rows if abs(row["injected_period_days"] - period) < 1e-5 and row["injected_depth_ppm"] == depth_ppm]
            groups[f"P={period:.6f}_depth={depth_ppm}ppm"] = {
                "injections": len(group),
                "recoveries": sum(bool(row["recovered"]) for row in group),
                "recovery_fraction": float(np.mean([row["recovered"] for row in group])),
            }

    null_curves = detrend_sector_products(raw_curves, "biweight", 1.0)
    null_curves = remove_periodic_signal_from_processed(null_curves, P_A, E_A, 0.08)
    shift_null = circular_shift_null(null_curves, realizations=2000)
    tls_result = search_tls(
        [DATA / filename for _, filename, _ in FILES],
        min_period=10.9, max_period=11.3, bin_minutes=10,
    )

    # Plot the sensitivity of fixed-ephemeris B depth to the detrending choices.
    fig, ax = plt.subplots(figsize=(9, 5.5))
    colors = {"median": "#3568a8", "biweight": "#d78224", "gp": "#438b64"}
    for method in ("median", "biweight", "gp"):
        subset = [row for row in rows if row["method"] == method]
        ax.errorbar(
            [r["window_days"] for r in subset],
            [r["published_B_ephemeris_depth_ppm"] for r in subset],
            yerr=[r["depth_error_ppm"] for r in subset],
            marker="o", capsize=3, label=method, color=colors[method],
        )
    ax.set(xlabel="Detrending window (days)", ylabel="Fixed-ephemeris B depth (ppm)",
           title="TIC 4206066: depth sensitivity to masked detrending")
    ax.grid(alpha=0.25)
    ax.legend(title="Method")
    fig.tight_layout()
    FIG.parent.mkdir(parents=True, exist_ok=True)
    fig.savefig(FIG, dpi=180)
    plt.close(fig)

    result = {
        "target": "TIC 4206066",
        "inputs": [{"sector": name, "rows": int(len(raw_curves[name][0]))} for name, _, _ in FILES],
        "published_B_ephemeris_used_for_diagnostics_only": {"period_days": P_B, "epoch_btjd": E_B, "duration_days": D_B},
        "detrending_sweep": rows,
        "local_period_window_shift_null": shift_null,
        "tls_comparison": tls_result,
        "injection_recovery": {
            "n_trials": len(injection_rows),
            "existing_candidate_dips_removed_before_injection": ["A near 3.182787 d", "B near 11.132745 d"],
            "grid_summary": groups,
            "trials": injection_rows,
            "interpretation": "Recovery fraction estimates pipeline sensitivity for these selected periods, depths, phases, reduction, and existing cadence. It is not a false-alarm probability; it does not validate either candidate.",
        },
        "unavailable_vetting": {
            "sector_110": "No Sector 110 light curve was downloaded; current workspace has S06/S32/S98 only and direct MAST access is not available from this runtime.",
            "centroid_and_difference_images": "No TPF pixel cubes/apertures were included, so no centroid shift or difference imaging was computed.",
            "gaia_neighbour_eclipsing_binary": "Existing Gaia DR3 blending screen is descriptive only; no resolved pixel localization or contemporaneous neighbor light curve is available.",
        },
        "caveats": [
            "Transit masking uses the reported B ephemeris for the sensitivity sweep; this is not a blind analysis.",
            "Biweight and GP trend models use fixed windows/scales and are not optimized or validated on independent data.",
            "Odd/even and half-phase box depths are diagnostics, not an eclipsing-binary validation or calibrated significance.",
            "Injection recovery does not estimate false-alarm probability; use a justified, red-noise-aware null ensemble for that.",
            "Signals A and B remain unconfirmed transit-like candidates; no planet discovery is claimed.",
        ],
    }
    OUT.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"depths": rows, "injection_summary": groups, "shift_null": shift_null, "tls": tls_result, "result_file": str(OUT.relative_to(ROOT)), "plot": str(FIG.relative_to(ROOT))}, indent=2))
    return result


if __name__ == "__main__":
    run()
