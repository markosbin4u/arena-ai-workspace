# M13 real-image smoke test

These five FITS exposures show the M13 (Messier 13) field and are used in the Astropy FITS-image tutorial to demonstrate opening and stacking astronomical exposures. The files are fetched from the public [`astropy/astropy-data`](https://github.com/astropy/astropy-data) repository. See [`scripts/download_m13_demo.sh`](../../../scripts/download_m13_demo.sh) for the reproducible download command.

![Preview of the first M13 FITS exposure](../../../docs/assets/m13-demo-frame.png)

- Header observation times run from 2013-05-05 04:09:39 to 04:10:26 UTC (about 47 seconds total).
- `observations.csv` lists the image filenames and observation times.
- The multi-megabyte FITS inputs are intentionally excluded from Git. Run the fetch script to obtain them.
- The PNG preview is a display-stretched rendering of the first frame only; it is not calibrated and has no WCS overlay.

## Trial run

Command used:

```bash
.venv/bin/skytrack scan data/demo/m13/observations.csv \
  --output data/demo/m13/candidates.csv \
  --threshold 6 --min-speed 0.01 --max-speed 20 --tolerance 2
```

Observed output: 59, 56, 51, 52, and 59 detections in the five frames, with **zero linked moving-source candidates** under those settings.

This is only a smoke test of the pipeline, **not a search that can rule out a planet**. M13 is a star-cluster field, not a purpose-selected outer-solar-system survey field. The sequence spans less than a minute, has no celestial WCS solution, and is not known to be astrometrically registered for this tool. It cannot meaningfully test for a very distant, slowly moving planet. A serious search needs suitable deep survey exposures over longer baselines, accurate registration/astrometry, and checks against known objects and artifacts.

## Sources

- [Astropy FITS image tutorial](https://learn.astropy.org/tutorials/FITS-images.html)
- [`astropy/astropy-data`](https://github.com/astropy/astropy-data)
