import unittest

import numpy as np

from skytrack.core import Detection, detect_sources, find_tracks


class DetectionTests(unittest.TestCase):
    def test_detects_bright_peak(self):
        rng = np.random.default_rng(3)
        image = rng.normal(0, 1, (80, 80)).astype(np.float32)
        image[30, 24] += 40
        detections = detect_sources(image, threshold_sigma=5)
        self.assertTrue(any(abs(d.x - 24) <= 1 and abs(d.y - 30) <= 1 for d in detections))


class TrackTests(unittest.TestCase):
    def test_links_mover_and_rejects_stationary_source(self):
        # A source moves 2 px/day horizontally; a fixed star should be rejected.
        frames = [
            [Detection(10, 10, 100), Detection(40, 40, 120)],
            [Detection(20, 10, 100), Detection(40, 40, 120)],
            [Detection(30, 10, 100), Detection(40, 40, 120)],
            [Detection(40, 10, 100), Detection(40, 40, 120)],
        ]
        tracks = find_tracks(frames, [60000, 60005, 60010, 60015], min_speed=0.5, max_speed=5, tolerance_px=0.1)
        self.assertTrue(tracks)
        self.assertEqual(tracks[0]["detection_count"], 4)
        self.assertAlmostEqual(tracks[0]["speed_px_per_day"], 2.0)
        self.assertAlmostEqual(tracks[0]["dy_px_per_day"], 0.0)

    def test_requires_at_least_three_observations(self):
        frames = [[Detection(1, 1, 10)], [], [Detection(3, 1, 10)]]
        tracks = find_tracks(frames, [60000, 60001, 60002], min_speed=0.1, max_speed=5, tolerance_px=0.2)
        self.assertEqual(tracks, [])


if __name__ == "__main__":
    unittest.main()
