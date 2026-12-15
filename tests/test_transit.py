import tempfile
import unittest
from pathlib import Path

import numpy as np
from astropy.io import fits

from skytrack.transit import search_transits


class TransitSearchTests(unittest.TestCase):
    def test_recovers_period_from_synthetic_light_curve(self):
        rng = np.random.default_rng(12)
        time = np.arange(0, 35, 0.02)
        period = 3.25
        epoch = 1.4
        phase = ((time - epoch + period / 2) % period) - period / 2
        flux = 1 + rng.normal(0, 0.0005, len(time))
        flux[np.abs(phase) < 0.07] -= 0.01
        err = np.full_like(flux, 0.0005)
        cols = [
            fits.Column(name="TIME", format="D", array=time),
            fits.Column(name="PDCSAP_FLUX", format="D", array=flux),
            fits.Column(name="PDCSAP_FLUX_ERR", format="D", array=err),
            fits.Column(name="QUALITY", format="J", array=np.zeros(len(time), dtype=np.int32)),
        ]
        with tempfile.TemporaryDirectory() as temp_dir:
            path = Path(temp_dir) / "synthetic_lc.fits"
            fits.HDUList([fits.PrimaryHDU(), fits.BinTableHDU.from_columns(cols)]).writeto(path)
            result = search_transits(path, min_period=1.0, max_period=6.0)
        self.assertAlmostEqual(result["period_days"], period, delta=0.01)
        self.assertGreater(result["depth_ppm"], 5000)


if __name__ == "__main__":
    unittest.main()
