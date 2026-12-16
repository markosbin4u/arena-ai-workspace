import numpy as np

from scripts.analyze_toi270d_positive_control import (
    D_MIN,
    D_MAX,
    EPHEMERIDES,
    _coverage,
)
from scripts.analyze_toi270d_event_times import _fit_event


def test_archive_epoch_converted_to_btjd_consistently():
    assert EPHEMERIDES["d"][1] == 1469.33823
    assert np.isclose(EPHEMERIDES["d"][2], 2.117 / 24)


def test_event_coverage_reports_expected_fixed_ephemeris_transits():
    period, epoch, duration = EPHEMERIDES["d"]
    time = np.arange(epoch - 0.2, epoch + period + 0.2, 0.01)
    events = _coverage(time, period, epoch, duration)
    assert len(events) == 2
    assert all(event["in_transit_points"] > 0 for event in events)
    assert all(not event["overlaps_gap"] for event in events)


def test_search_duration_bounds_cover_the_archive_duration():
    duration = EPHEMERIDES["d"][2]
    assert D_MIN < duration < D_MAX


def test_event_time_fit_recovers_injected_shift_on_registered_grid():
    period, predicted, duration = EPHEMERIDES["d"]
    time = np.arange(predicted - 0.36, predicted + 0.36, 2 / 1440)
    actual = predicted + 0.02
    flux = np.ones_like(time)
    flux[np.abs(time - actual) <= duration / 2] -= 0.002
    error = np.full_like(time, 0.0002)
    result = _fit_event(time, flux, error, predicted, cycle=0)
    assert result["status"] == "timing_fit_exploratory"
    assert abs(result["fitted_center_btjd"] - actual) <= 0.0005
    assert result["depth_ppm"] > 1500
