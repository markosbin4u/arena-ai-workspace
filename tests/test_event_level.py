import numpy as np

from scripts.analyze_tic4206066_event_level import (
    D_B,
    E_B,
    P_B,
    _event_centers,
    _mask,
    _weighted_mean,
)


def test_event_mask_is_periodic_and_margin_expands_window():
    time = np.array([E_B, E_B + D_B / 2 - 1e-8, E_B + D_B / 2 + 0.01, E_B + P_B])
    mask = _mask(time, P_B, E_B, D_B)
    expanded = _mask(time, P_B, E_B, D_B, margin=0.02)
    assert mask.tolist() == [True, True, False, True]
    assert expanded.tolist() == [True, True, True, True]


def test_event_centers_only_returns_windows_touching_time_range():
    time = np.linspace(E_B - 0.1, E_B + P_B + 0.1, 100)
    centers = _event_centers(time)
    assert centers.shape == (2,)
    assert np.allclose(centers, [E_B, E_B + P_B])


def test_weighted_mean_returns_inverse_variance_error():
    mean, error = _weighted_mean(np.array([1.0, 3.0]), np.array([1.0, 2.0]))
    assert np.isclose(mean, 1.4)
    assert np.isclose(error, np.sqrt(0.8))
