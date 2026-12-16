import numpy as np

from scripts.analyze_tic4206066_preregistered_search import _coverage


def test_coverage_reports_events_with_points_and_gap_crossing():
    # A long gap straddles the event centered at day 1; an event at day 4 is observed.
    time = np.concatenate((np.arange(0.0, 0.85, 0.01), np.arange(1.15, 5.01, 0.01)))
    result = _coverage(time, period=3.0, epoch=1.0, duration=0.2)
    event_at_one = next(row for row in result["cycle_point_counts"] if abs(row["center_btjd"] - 1.0) < 1e-9)
    event_at_four = next(row for row in result["cycle_point_counts"] if abs(row["center_btjd"] - 4.0) < 1e-9)
    assert event_at_one["in_transit_points"] == 0
    assert event_at_one["touches_gap"] is True
    assert event_at_four["in_transit_points"] > 0
    assert result["events_with_zero_in_transit_cadences"] >= 1
    assert result["events_overlapping_detected_gap"] >= 1


def test_coverage_reports_sector_edge_overlap():
    time = np.arange(0.0, 5.0, 0.01)
    result = _coverage(time, period=3.0, epoch=0.0, duration=0.2)
    assert result["events_overlapping_sector_edge"] >= 1
