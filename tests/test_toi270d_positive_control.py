import numpy as np

from scripts.analyze_toi270d_positive_control import (
    D_MIN,
    D_MAX,
    EPHEMERIDES,
    _coverage,
)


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
