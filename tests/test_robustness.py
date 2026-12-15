import numpy as np
import pytest

from skytrack.robustness import (
    detrend_flux,
    inject_box_transits,
    odd_even_secondary,
    recover_injection,
    transit_mask,
)


def test_transit_mask_and_injection_depth():
    time = np.linspace(0, 20, 2001)
    flux = np.ones_like(time)
    masked = transit_mask(time, period=5, epoch=1, duration=0.2)
    injected = inject_box_transits(time, flux, period=5, epoch=1, duration=0.2, depth_ppm=800)
    assert np.count_nonzero(masked) > 0
    assert np.allclose(injected[masked], 0.9992)
    assert np.allclose(injected[~masked], 1.0)


def test_masked_detrending_preserves_injected_transits():
    rng = np.random.default_rng(90)
    time = np.arange(0, 20, 0.01)
    slow_trend = 1 + 0.008 * np.sin(2 * np.pi * time / 8)
    flux = slow_trend + rng.normal(0, 0.0002, len(time))
    mask = transit_mask(time, period=3, epoch=0.4, duration=0.12, margin=0.02)
    flux = inject_box_transits(time, flux, period=3, epoch=0.4, duration=0.12, depth_ppm=1000)
    flat, _, trend = detrend_flux(time, flux, np.full_like(time, 0.0002), window_days=1.0, mask=mask)
    assert np.all(np.isfinite(trend))
    assert np.median(flat[mask]) < np.median(flat[~mask])
    assert np.median(1 - flat[mask]) > 0.0007


def test_gp_detrender_returns_finite_curve():
    time = np.arange(0, 3, 0.02)
    flux = 1 + 0.002 * np.sin(time * 2) + 0.0001 * np.cos(time * 30)
    flat, error, trend = detrend_flux(time, flux, np.full_like(time, 0.0001), method="gp", window_days=0.7)
    assert np.all(np.isfinite(flat))
    assert np.all(np.isfinite(error))
    assert np.all(trend > 0)


def test_biweight_detrending_uses_transit_mask():
    pytest.importorskip("wotan")
    time = np.arange(0, 12, 0.02)
    flux = 1 + 0.005 * np.sin(time)
    flux = inject_box_transits(time, flux, period=3, epoch=0.4, duration=0.12, depth_ppm=1200)
    mask = transit_mask(time, 3, 0.4, 0.12, margin=0.03)
    flat, _, trend = detrend_flux(time, flux, np.full_like(time, 0.0002),
                                  method="biweight", window_days=0.8, mask=mask)
    assert np.all(np.isfinite(flat))
    assert np.all(trend > 0)
    assert np.median(flat[mask]) < np.median(flat[~mask])


def test_odd_even_and_secondary_metrics_include_known_primary():
    rng = np.random.default_rng(3)
    time = np.arange(0, 40, 0.01)
    period, epoch, duration = 4.0, 0.5, 0.16
    flux = 1 + rng.normal(0, 0.0001, len(time))
    flux = inject_box_transits(time, flux, period=period, epoch=epoch,
                               duration=duration, depth_ppm=1200)
    result = odd_even_secondary(time, flux, np.full_like(time, 0.0001),
                                period=period, epoch=epoch, duration=duration)
    assert result["primary_points"] > 0
    assert result["odd_depth_ppm"] > 800
    assert result["even_depth_ppm"] > 800
    assert result["secondary_half_phase_depth_ppm"] < 300


def test_local_injection_recovery_finds_synthetic_signal():
    rng = np.random.default_rng(42)
    time = np.arange(0, 90, 0.02)
    flux = 1 + rng.normal(0, 0.0004, len(time))
    error = np.full_like(time, 0.0004)
    result = recover_injection(time, flux, error, period=5.2, epoch=1.0,
                               duration=0.12, depth_ppm=1500,
                               period_tolerance=0.015, trial_periods=101)
    assert result["recovered"]
    assert abs(result["recovered_period_days"] - 5.2) < 0.01
    assert result["recovered_depth_ppm"] > 800
    assert abs(result["marginal_injection_depth_ppm"] - 1500) < 100
