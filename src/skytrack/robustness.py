"""Transit-shape utilities for reproducible robustness and injection tests.

These are analysis helpers, not planet-validation routines. In particular,
injection recovery measures sensitivity; it is not by itself a false-alarm
probability. Empirical null calibration must state and validate its null model.
"""
from __future__ import annotations

from typing import Literal

import numpy as np
from scipy.ndimage import median_filter

DetrendMethod = Literal["median", "biweight", "gp"]


def transit_mask(
    time: np.ndarray,
    period: float,
    epoch: float,
    duration: float,
    *,
    margin: float = 0.0,
) -> np.ndarray:
    """Return samples within periodic transit windows, optionally expanded by margin."""
    if period <= 0 or duration <= 0 or margin < 0:
        raise ValueError("period and duration must be positive; margin cannot be negative")
    phase_distance = np.abs((np.asarray(time, dtype=float) - epoch + period / 2) % period - period / 2)
    return phase_distance <= duration / 2 + margin


def inject_box_transits(
    time: np.ndarray,
    flux: np.ndarray,
    *,
    period: float,
    epoch: float,
    duration: float,
    depth_ppm: float,
) -> np.ndarray:
    """Multiplicatively inject a periodic box-shaped transit into normalized flux."""
    if not 0 <= depth_ppm < 1_000_000:
        raise ValueError("depth_ppm must be in [0, 1,000,000)")
    output = np.asarray(flux, dtype=float).copy()
    output[transit_mask(time, period, epoch, duration)] *= 1 - depth_ppm * 1e-6
    return output


def _gp_trend(
    time: np.ndarray,
    flux: np.ndarray,
    error: np.ndarray,
    training: np.ndarray,
    length_scale: float,
) -> np.ndarray:
    """Matern-3/2 inducing-point GP smoother with fixed hyperparameters.

    The low-rank inducing grid keeps this practical for TESS light curves. It is
    deliberately a fixed-scale smoother, not a marginal-likelihood-optimized GP.
    """
    x = np.asarray(time, dtype=float)
    y = np.asarray(flux, dtype=float)
    if np.count_nonzero(training) < 4:
        return np.full_like(y, np.nanmedian(y))
    train_x, train_y = x[training], y[training]
    train_err = np.asarray(error, dtype=float)[training]
    n_inducing = min(240, max(16, int(np.ceil((x[-1] - x[0]) / max(length_scale / 3, 1e-6)))))
    inducing_x = np.linspace(train_x[0], train_x[-1], min(n_inducing, len(train_x)))
    amp = 1.4826 * np.median(np.abs(train_y - np.median(train_y)))
    amp = max(float(amp), float(np.nanmedian(train_err)), 1e-8)
    noise_var = max(float(np.nanmedian(train_err**2)), (amp * 1e-3) ** 2, 1e-14)
    scale = max(float(length_scale), np.finfo(float).eps)
    root3 = np.sqrt(3.0)

    def kernel(a: np.ndarray, b: np.ndarray) -> np.ndarray:
        distance = np.abs(a[:, None] - b[None, :]) / scale
        z = root3 * distance
        return amp**2 * (1 + z) * np.exp(-z)

    k_mm = kernel(inducing_x, inducing_x)
    k_mm.flat[:: len(inducing_x) + 1] += noise_var + amp**2 * 1e-10
    # Interpolate observed residuals onto inducing points. A small diagonal
    # regularizer handles uneven or repeated cadence times.
    inducing_y = np.interp(inducing_x, train_x, train_y)
    alpha = np.linalg.solve(k_mm, inducing_y - np.median(train_y))
    trend = np.median(train_y) + kernel(x, inducing_x) @ alpha
    return trend


def detrend_flux(
    time: np.ndarray,
    flux: np.ndarray,
    error: np.ndarray | None = None,
    *,
    window_days: float = 1.0,
    method: DetrendMethod = "median",
    mask: np.ndarray | None = None,
    gap_factor: float = 3.0,
) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    """Detrend a normalized light curve, returning flattened flux, error, trend.

    A supplied boolean mask is excluded from trend estimation and is suitable for
    masking known/predicted transit windows. Segments are split at long cadence gaps.
    """
    t = np.asarray(time, dtype=float)
    y = np.asarray(flux, dtype=float)
    if t.ndim != 1 or y.shape != t.shape or len(t) < 5:
        raise ValueError("time and flux must be matching 1-D arrays with at least 5 samples")
    if not np.all(np.isfinite(t)) or not np.all(np.isfinite(y)):
        raise ValueError("time and flux must be finite; filter invalid samples first")
    if window_days <= 0:
        raise ValueError("window_days must be positive")
    dy = np.zeros_like(y) if error is None else np.asarray(error, dtype=float)
    if dy.shape != y.shape or np.any(~np.isfinite(dy)) or np.any(dy < 0):
        raise ValueError("error must match flux and contain finite nonnegative values")
    transit = np.zeros(len(y), dtype=bool) if mask is None else np.asarray(mask, dtype=bool)
    if transit.shape != y.shape:
        raise ValueError("mask must match flux shape")
    if method not in ("median", "biweight", "gp"):
        raise ValueError("method must be 'median', 'biweight', or 'gp'")

    order = np.argsort(t)
    inverse_order = np.argsort(order)
    t, y, dy, transit = t[order], y[order], dy[order], transit[order]
    differences = np.diff(t)
    positive = differences[differences > 0]
    cadence = float(np.median(positive)) if positive.size else float(window_days / 100)
    splits = np.flatnonzero(differences > gap_factor * cadence) + 1
    trend = np.empty_like(y)
    for segment in np.split(np.arange(len(y)), splits):
        if segment.size < 5:
            trend[segment] = np.nanmedian(y[segment])
            continue
        st, sy, se, sm = t[segment], y[segment], dy[segment], transit[segment]
        training = ~sm
        if np.count_nonzero(training) < 5:
            training = np.ones_like(sm, dtype=bool)
        if method == "median":
            filled = sy.copy()
            if np.any(~training):
                filled[~training] = np.interp(st[~training], st[training], sy[training])
            window = max(5, int(round(window_days / cadence)))
            window = min(window if window % 2 else window + 1, len(segment) if len(segment) % 2 else len(segment) - 1)
            if window < 3:
                trend[segment] = np.nanmedian(sy)
            else:
                trend[segment] = median_filter(filled, size=window, mode="nearest")
        elif method == "biweight":
            try:
                from wotan import flatten
            except ImportError as exc:
                raise ImportError("biweight detrending requires the research extra: pip install -e '.[research]'") from exc
            _, local_trend = flatten(
                st, sy, window_length=window_days, method="biweight",
                mask=~training, return_trend=True, break_tolerance=None,
            )
            trend[segment] = np.asarray(local_trend, dtype=float)
        else:
            trend[segment] = _gp_trend(st, sy, se, training, window_days)
    good_trend = np.isfinite(trend) & (trend > 0)
    fallback = float(np.nanmedian(y))
    trend[~good_trend] = fallback
    flat = y / trend
    flat_error = dy / trend
    return flat[inverse_order], flat_error[inverse_order], trend[inverse_order]


def _weighted_depth(flux: np.ndarray, error: np.ndarray, selected: np.ndarray) -> tuple[float | None, float | None, int]:
    good = selected & np.isfinite(flux) & np.isfinite(error) & (error > 0)
    if not np.any(good):
        return None, None, 0
    weights = 1 / error[good] ** 2
    mean = float(np.sum(weights * flux[good]) / np.sum(weights))
    uncertainty = float(np.sqrt(1 / np.sum(weights)))
    return (1 - mean) * 1e6, uncertainty * 1e6, int(np.count_nonzero(good))


def odd_even_secondary(
    time: np.ndarray,
    flux: np.ndarray,
    error: np.ndarray,
    *,
    period: float,
    epoch: float,
    duration: float,
) -> dict[str, float | int | None]:
    """Measure simple odd/even transit-depth difference and half-phase dip.

    Estimates are weighted in/out-of-event box means. They are diagnostic only;
    event-level covariance, red noise, dilution, and search trials are not modeled.
    """
    t, y, dy = (np.asarray(x, dtype=float) for x in (time, flux, error))
    if t.shape != y.shape or y.shape != dy.shape:
        raise ValueError("time, flux, and error must have matching shapes")
    cycle = np.rint((t - epoch) / period).astype(np.int64)
    centers = epoch + cycle * period
    in_primary = np.abs(t - centers) <= duration / 2
    odd = in_primary & ((cycle % 2) != 0)
    even = in_primary & ((cycle % 2) == 0)
    primary = in_primary
    secondary = transit_mask(t, period, epoch + period / 2, duration)
    odd_depth, odd_error, odd_n = _weighted_depth(y, dy, odd)
    even_depth, even_error, even_n = _weighted_depth(y, dy, even)
    sec_depth, sec_error, sec_n = _weighted_depth(y, dy, secondary)
    delta = None
    delta_sigma = None
    if odd_depth is not None and even_depth is not None:
        delta = odd_depth - even_depth
        combined = np.hypot(float(odd_error), float(even_error))
        delta_sigma = delta / combined if combined > 0 else None
    return {
        "odd_depth_ppm": odd_depth,
        "odd_depth_error_ppm": odd_error,
        "odd_points": odd_n,
        "even_depth_ppm": even_depth,
        "even_depth_error_ppm": even_error,
        "even_points": even_n,
        "odd_minus_even_ppm": delta,
        "odd_even_difference_sigma": delta_sigma,
        "secondary_half_phase_depth_ppm": sec_depth,
        "secondary_half_phase_error_ppm": sec_error,
        "secondary_points": sec_n,
        "primary_points": int(np.count_nonzero(primary)),
        "warning": "Exploratory box-depth diagnostics only; not an eclipsing-binary or planet validation test.",
    }


def recover_injection(
    time: np.ndarray,
    flux: np.ndarray,
    error: np.ndarray,
    *,
    period: float,
    epoch: float,
    duration: float,
    depth_ppm: float,
    period_tolerance: float,
    trial_periods: int = 301,
    baseline_flux: np.ndarray | None = None,
    already_injected: bool = False,
) -> dict[str, float | bool | int]:
    """Inject a box signal (or search an already-injected curve) around its period.

    When ``already_injected`` is true, ``flux`` must be the post-detrending injected
    curve and ``baseline_flux`` the identically processed curve without that injection.
    This isolates injected depth from any pre-existing astrophysical variability.
    """
    from astropy.timeseries import BoxLeastSquares

    if period_tolerance <= 0 or trial_periods < 3:
        raise ValueError("period_tolerance must be positive and trial_periods at least 3")
    original = np.asarray(flux, dtype=float)
    if already_injected:
        if baseline_flux is None or np.asarray(baseline_flux).shape != original.shape:
            raise ValueError("already_injected requires a matching baseline_flux")
        injected = original
        baseline = np.asarray(baseline_flux, dtype=float)
    else:
        baseline = original
        injected = inject_box_transits(time, original, period=period, epoch=epoch,
                                       duration=duration, depth_ppm=depth_ppm)
    periods = np.linspace(period * (1 - period_tolerance), period * (1 + period_tolerance), trial_periods)
    durations = np.array([duration * 0.7, duration, duration * 1.3])
    durations = durations[(durations > 0) & (durations < period / 2)]
    model = BoxLeastSquares(time, injected, dy=error)
    result = model.power(periods, duration=durations)
    best = int(np.nanargmax(result.power))
    recovered_period = float(result.period[best])
    period_resolution = float(periods[1] - periods[0])
    recovery_tolerance = max(2 * period_resolution, period * period_tolerance / 10)
    injected_depth, injected_depth_error = model.compute_stats(period, duration, epoch)["depth"]
    baseline_depth, _ = BoxLeastSquares(time, baseline, dy=error).compute_stats(period, duration, epoch)["depth"]
    excess_depth_ppm = float((injected_depth - baseline_depth) * 1e6)
    excess_depth_error_ppm = float(injected_depth_error * 1e6)
    excess_snr = excess_depth_ppm / excess_depth_error_ppm if excess_depth_error_ppm > 0 else 0.0
    depth_ratio = excess_depth_ppm / depth_ppm if depth_ppm > 0 else 0.0
    return {
        "injected_period_days": float(period),
        "injected_epoch": float(epoch),
        "injected_duration_days": float(duration),
        "injected_depth_ppm": float(depth_ppm),
        "recovered_period_days": recovered_period,
        "recovered_duration_days": float(result.duration[best]),
        "recovered_depth_ppm": float(result.depth[best] * 1e6),
        "recovered_depth_snr": float(result.depth[best] / result.depth_err[best]) if result.depth_err[best] > 0 else 0.0,
        "marginal_injection_depth_ppm": excess_depth_ppm,
        "marginal_injection_depth_error_ppm": excess_depth_error_ppm,
        "marginal_injection_depth_snr": float(excess_snr),
        "marginal_depth_fraction_of_injected": float(depth_ratio),
        "bls_power": float(result.power[best]),
        "recovery_tolerance_days": recovery_tolerance,
        "recovered": bool(abs(recovered_period - period) <= recovery_tolerance and 0.5 <= depth_ratio <= 1.5 and excess_snr >= 5),
        "note": "Injection sensitivity estimate only; does not measure a false-alarm probability.",
    }
