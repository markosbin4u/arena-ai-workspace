"""Regression tests for robustness.py (v2).

Change the import below if the module lives in a package (e.g. ``from skytrack.robustness import ...``).
Tests that need astropy or Wotan are skipped automatically when the corresponding
optional dependency is not installed; ``biweight_np`` is also covered without extras.
"""
import numpy as np
import pytest

from skytrack import robustness as rb


def _lc(days=27.0, cadence_min=2.0, sigma=8e-4, seed=0, wiggle=3e-3, wiggle_period=7.3, start=0.0):
    rng = np.random.default_rng(seed)
    t = start + np.arange(0, days, cadence_min / 1440)
    y = 1 + wiggle * np.sin(2 * np.pi * t / wiggle_period) + rng.normal(0, sigma, t.size)
    return t, y, np.full_like(y, sigma)


# ---- masks / injection ------------------------------------------------------
def test_transit_mask_wraps_around_period():
    t = np.array([0.0, 0.04, 0.5, 9.97, 10.02, 10.5])
    m = rb.transit_mask(t, period=10.0, epoch=0.0, duration=0.1)
    assert m.tolist() == [True, True, False, True, True, False]


def test_trapezoid_with_zero_ingress_equals_box():
    t, y, _ = _lc(days=5)
    kw = dict(period=2.0, epoch=0.5, duration=0.1, depth_ppm=1000)
    assert np.allclose(rb.inject_trapezoid_transits(t, y, ingress_fraction=0.0, **kw),
                       rb.inject_box_transits(t, y, **kw))


def test_trapezoid_has_flat_bottom_and_sloped_edges():
    t = np.linspace(-0.1, 0.1, 2001)
    out = rb.inject_trapezoid_transits(t, np.ones_like(t), period=5.0, epoch=0.0,
                                       duration=0.1, depth_ppm=1000, ingress_fraction=0.2)
    assert np.isclose(out[np.argmin(np.abs(t))], 1 - 1e-3)
    edge = out[np.argmin(np.abs(t - 0.045))]  # inside the ingress ramp
    assert 1 - 1e-3 < edge < 1.0


# ---- detrending: regression tests for the v1 bugs ---------------------------
def test_mixed_cadence_block_is_not_wiped():
    """v1 used one global cadence: the 10-min block came back as exactly 1.0."""
    rng = np.random.default_rng(1)
    t = np.concatenate([np.arange(0, 20, 2 / 1440), np.arange(60, 80, 10 / 1440)])
    y = 1 + rng.normal(0, 1e-3, t.size)
    flat, _, _ = rb.detrend_flux(t, y, np.full_like(y, 1e-3), window_days=1.0, method="median")
    block = t >= 60
    assert flat[block].std() > 0.8 * y[block].std()
    assert flat[~block].std() > 0.8 * y[~block].std()


def test_explicit_segments_force_split():
    t = np.arange(0, 6, 2 / 1440)
    y = np.where(t < 3, 1.0, 1.01)  # a step at day 3, no gap in time
    labels = (t >= 3).astype(int)
    # a smoothing method (gp) makes the effect visible; a median filter preserves steps by itself
    flat, _, _ = rb.detrend_flux(t, y, None, window_days=2.0, method="gp", segments=labels)
    assert np.abs(flat - 1).max() < 1e-6  # each side flattened on its own level
    flat_one, _, _ = rb.detrend_flux(t, y, None, window_days=2.0, method="gp")
    assert np.abs(flat_one - 1).max() > 1e-3  # without segments the step leaks


def test_masked_samples_warn_when_mask_is_ignored():
    t, y, e = _lc(days=2)
    with pytest.warns(RuntimeWarning):
        rb.detrend_flux(t, y, e, mask=np.ones_like(y, dtype=bool))


def test_detrend_preserves_input_order():
    t, y, e = _lc(days=5)
    perm = np.random.default_rng(3).permutation(t.size)
    a = rb.detrend_flux(t, y, e, window_days=1.0)[0]
    b = rb.detrend_flux(t[perm], y[perm], e[perm], window_days=1.0)[0]
    assert np.allclose(a[perm], b)


# ---- depth retention (masking matters; methods behave) -----------------------
EPH = dict(period=4.3, epoch=1.7, duration=0.12, depth_ppm=2000.0)


def test_masking_improves_depth_retention_for_every_method():
    t, y, e = _lc(seed=5)
    for method, window in (("median", 0.5), ("gp", 0.5), ("biweight_np", 0.5)):
        un = rb.depth_retention(t, y, e, window_days=window, method=method, mask_transits=False, **EPH)
        ma = rb.depth_retention(t, y, e, window_days=window, method=method, mask_transits=True, **EPH)
        assert ma["retention"] >= un["retention"] - 0.02, method
        assert 0.7 < ma["retention"] < 1.3, (method, ma)


def test_wotan_biweight_masks_an_injected_transit_when_research_extra_is_installed():
    pytest.importorskip("wotan")
    time = np.arange(0, 10, 0.02)
    flux = 1 + 0.005 * np.sin(time) + np.random.default_rng(1).normal(0, 0.0002, time.size)
    period, epoch, duration = 2.0, 0.5, 0.1
    flux = rb.inject_box_transits(time, flux, period=period, epoch=epoch,
                                  duration=duration, depth_ppm=1000)
    mask = rb.transit_mask(time, period, epoch, duration, margin=0.05)
    flat, _, trend = rb.detrend_flux(time, flux, np.full_like(time, 0.0002),
                                     method="biweight", window_days=1.0, mask=mask)
    inside = rb.transit_mask(time, period, epoch, duration)
    outside = ~mask
    recovered_depth_ppm = (np.median(flat[outside]) - np.median(flat[inside])) * 1e6
    assert np.all(np.isfinite(trend))
    assert 800 < recovered_depth_ppm < 1200


def test_gp_tracks_a_smooth_trend():
    t, y, e = _lc(seed=7, sigma=5e-4)
    flat, _, trend = rb.detrend_flux(t, y, e, window_days=1.5, method="gp")
    truth = 1 + 3e-3 * np.sin(2 * np.pi * t / 7.3)
    assert np.sqrt(np.mean((trend - truth) ** 2)) < 4e-4
    assert flat.std() < 1.2 * 5e-4


def test_gp_does_not_amplify_pure_noise():
    rng = np.random.default_rng(9)
    t = np.arange(0, 27, 2 / 1440)
    y = 1 + rng.normal(0, 8e-4, t.size)
    flat, _, _ = rb.detrend_flux(t, y, np.full_like(y, 8e-4), window_days=1.0, method="gp")
    assert flat.std() < 1.1 * y.std()


def test_biweight_np_ignores_masked_outliers():
    t, y, e = _lc(seed=11, wiggle=0.0)
    y2 = y.copy()
    m = rb.transit_mask(t, 4.3, 1.7, 0.12)
    y2[m] -= 5e-3
    flat, _, _ = rb.detrend_flux(t, y2, e, window_days=1.0, method="biweight_np", mask=m)
    assert abs(np.mean(flat[m]) - (1 - 5e-3)) < 5e-4  # trend untouched by the dip


# ---- vetting diagnostics -------------------------------------------------------
def test_baseline_offset_does_not_fake_a_secondary():
    """v1 compared with 1.0: +150 ppm offset gave a ~3.8 sigma 'secondary' with no signal."""
    rng = np.random.default_rng(1)
    t = np.arange(0, 27, 2 / 1440)
    flux = 1 + 150e-6 + rng.normal(0, 8e-4, t.size)
    r = rb.odd_even_secondary(t, flux, np.full_like(flux, 8e-4), period=4.3, epoch=1.7, duration=0.12)
    assert abs(r["secondary_half_phase_sigma"]) < 3.0
    assert abs(r["odd_even_difference_sigma"]) < 3.0
    assert abs(r["baseline_flux"] - (1 + 150e-6)) < 1e-4


def test_real_odd_even_difference_is_detected():
    t, y, e = _lc(seed=2, wiggle=0.0)
    cycle = np.rint((t - 1.7) / 4.3).astype(int)
    inside = np.abs(t - (1.7 + cycle * 4.3)) <= 0.06
    y = y.copy()
    y[inside & (cycle % 2 == 0)] -= 2000e-6
    y[inside & (cycle % 2 == 1)] -= 5000e-6
    r = rb.odd_even_secondary(t, y, e, period=4.3, epoch=1.7, duration=0.12)
    assert abs(r["odd_even_difference_sigma"]) > 5


def test_diagnostics_survive_zero_errors():
    t, y, _ = _lc(seed=4, wiggle=0.0)
    r = rb.odd_even_secondary(t, y, np.zeros_like(y), period=4.3, epoch=1.7, duration=0.12)
    assert r["primary_depth_ppm"] is not None


# ---- period grid / bookkeeping ----------------------------------------------------
def test_period_grid_follows_the_baseline():
    short = rb.bls_period_grid(baseline_days=27, period_min=4.2, period_max=4.4, duration=0.12)
    long = rb.bls_period_grid(baseline_days=2500, period_min=4.2, period_max=4.4, duration=0.12)
    assert long.size > 50 * short.size
    drift = np.max(np.diff(long) / long[:-1]) * 2500  # worst drift of the last transit (days)
    assert drift <= 0.12 / 4 * 1.01


def test_period_grid_refuses_to_silently_coarsen():
    with pytest.raises(ValueError):
        rb.bls_period_grid(baseline_days=2500, period_min=1, period_max=100, duration=0.1, max_trials=1000)


def test_wilson_interval_behaves_at_the_edges():
    lo, hi = rb.wilson_interval(0, 20)
    assert lo == 0.0 and 0.1 < hi < 0.25
    lo, hi = rb.wilson_interval(20, 20)
    assert hi == 1.0 and 0.75 < lo < 0.95
    assert np.isnan(rb.wilson_interval(0, 0)[0])


def test_random_injections_avoid_the_real_candidates():
    t, _, _ = _lc(days=60, cadence_min=10)
    real = (4.3, 1.7, 0.12)
    rng = np.random.default_rng(0)
    draws = rb.random_injection_parameters(rng, t, n=30, period_range=(2, 12),
                                           depth_range_ppm=(500, 5000), exclude=[real])
    real_window = rb.transit_mask(t, *real, margin=0.06)
    for d in draws:
        window = rb.transit_mask(t, d["period"], d["epoch"], d["duration"])
        assert not np.any(window & real_window)
        assert 2 <= d["period"] <= 12 and 500 <= d["depth_ppm"] <= 5000


def test_summarize_recovery_bins():
    rows = rb.summarize_recovery(
        [{"injected_depth_ppm": d, "recovered": d > 1500} for d in (500, 700, 900, 1200, 2000, 3000, 4000)],
        depth_edges_ppm=[400, 1500, 5000])
    assert [r["n"] for r in rows] == [4, 3]
    assert [r["recovered"] for r in rows] == [0, 3]


# ---- BLS-dependent tests (need astropy) -----------------------------------------------
def test_recover_injection_finds_an_obvious_signal_and_not_an_empty_one():
    pytest.importorskip("astropy")
    t, y, e = _lc(seed=12, wiggle=0.0, cadence_min=10)
    kw = dict(period=4.3, epoch=1.7, duration=0.12, period_tolerance=0.02)
    strong = rb.recover_injection(t, y, e, depth_ppm=6000, **kw)
    none = rb.recover_injection(t, y, e, depth_ppm=0, **kw)
    assert strong["recovered"] and not none["recovered"]
    assert strong["n_trial_periods"] > 3


def test_wide_search_reports_mode_and_sde():
    pytest.importorskip("astropy")
    t, y, e = _lc(seed=13, wiggle=0.0, cadence_min=10)
    r = rb.recover_injection(t, y, e, period=4.3, epoch=1.7, duration=0.12, depth_ppm=8000,
                             search_range=(2.0, 8.0), min_sde=5.0)
    assert r["search_mode"] == "wide" and r["sde"] > 0


def test_recovery_uncertainty_includes_baseline_curve_errors():
    pytest.importorskip("astropy")
    t, base, err = _lc(days=40, cadence_min=10, seed=30, wiggle=0.0)
    params = dict(period=4.3, epoch=1.7, duration=0.12, depth_ppm=3000,
                  period_tolerance=0.01, trial_periods=81, already_injected=True)
    injected = rb.inject_box_transits(t, base, period=params["period"], epoch=params["epoch"],
                                      duration=params["duration"], depth_ppm=params["depth_ppm"])
    ordinary = rb.recover_injection(t, injected, err, baseline_flux=base, **params)
    large_base_error = rb.recover_injection(t, injected, err, baseline_flux=base,
                                            baseline_error=4 * err, **params)
    assert large_base_error["marginal_injection_depth_error_ppm"] > ordinary["marginal_injection_depth_error_ppm"]


def test_campaign_end_to_end_runs_and_summarizes():
    pytest.importorskip("astropy")
    t, y, e = _lc(days=40, cadence_min=10, seed=14)
    rng = np.random.default_rng(1)
    inj = rb.random_injection_parameters(rng, t, n=3, period_range=(3, 6), depth_range_ppm=(4000, 8000))
    res = rb.run_injection_campaign(t, y, e, inj, detrend_kwargs={"window_days": 1.0, "method": "median"})
    assert len(res) == 3
    assert sum(r["recovered"] for r in res) >= 1
    assert rb.summarize_recovery(res)
