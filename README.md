# Skytrack

Skytrack is an early-stage, reproducible toolkit for screening astronomical image sequences for moving point sources and TESS/Kepler light curves for periodic transit-like dips. It is a research prototype—not an automated planet-discovery or validation system.

> **Status:** No new planet or solar-system body has been discovered or confirmed in this project. TIC 4206066 is a previously reported candidate that we re-analysed. The WASP-126 b run is a known-planet positive control.

## What it does

- Reads FITS, PNG, TIFF, or JPEG image sequences with observation times in a CSV manifest.
- Detects local peaks and links detections across aligned images with approximate linear tracks.
- Reads sky coordinates from FITS WCS when available.
- Runs a bounded Box Least Squares (BLS) search on one or more TESS/Kepler FITS light curves, with optional Transit Least Squares (TLS).
- Provides masked median/biweight/low-rank GP detrending, odd/even and half-phase checks, and injection-recovery helpers for robustness experiments.
- Saves candidate tracks as CSV and transit-search results as JSON.

## Important limitations

- Image-sequence inputs must already be from the same field, have the same dimensions, and be registered to a common pixel grid. Skytrack does not perform astrometric calibration or cosmic-ray removal.
- Skytrack does not crawl sky surveys or fetch observations automatically. Data acquisition is handled only by the documented example scripts.
- Image motion is fitted in pixels and is approximately linear; this does not infer an orbit or identify the object.
- Variable stars, image defects, asteroids, and satellites can make false positives. A software candidate is not a discovery.
- BLS peaks can be caused by systematics, eclipsing binaries, blends, or noise. The reported SNR is not a false-alarm probability or a planet validation.
- A credible distant-object search requires suitable multi-epoch data, calibrated astrometry, known-object cross-matching, artifact rejection, orbit fitting, and independent review.

## Installation

Python 3.10 or newer is required:

For a fully pinned development/research environment and tests:

```bash
make setup
```

The lock pins the Python 3.11 dependency set used by CI. For a lightweight install without the research extras, `python -m pip install -e '.[test]'` remains available; install `.[research]` to use TLS, Wotan biweight detrending, and the figure-generation scripts.

## Moving-source image screening

Create an `observations.csv` manifest with image paths and UTC ISO-8601 or MJD times:

```csv
image,time
images/frame_01.fits,2025-01-01T02:00:00
images/frame_02.fits,2025-01-02T02:00:00
images/frame_03.fits,2025-01-03T02:00:00
```

Relative paths are resolved against the manifest directory. FITS headers may supply `MJD-OBS` or `DATE-OBS`; explicitly listing times makes the observation sequence reproducible.

```bash
skytrack scan observations.csv --output candidates.csv
```

Useful options:

```bash
skytrack scan observations.csv \
  --output candidates.csv \
  --threshold 6 \
  --min-detections 3 \
  --min-speed 0.25 \
  --max-speed 20 \
  --tolerance 2
```

Speed is in pixels/day and tolerance is in pixels. Visually inspect every candidate and verify it with independent data.

## TESS/Kepler transit screening

```bash
skytrack transit path/to/lightcurve.fits \
  --min-period 0.5 --max-period 10 \
  --output result.json
```

Multiple sectors can be analysed together by passing several FITS paths. The default is 10-minute binning; use `--bin-minutes 0` to disable it. Add `--tls` to run Transit Least Squares as a complementary check and include its SDE/FAP outputs in the JSON:

```bash
skytrack transit path/to/sector_1.fits path/to/sector_2.fits \
  --min-period 0.5 --max-period 10 --tls --output result.json
```

BLS and TLS are screening tools, not planet validation. TLS package SDE/FAP values can be unavailable or misleading with large data gaps and are not a calibrated astrophysical false-alarm probability. The search grid and BLS output also do not perform a complete false-positive or multiple-trials analysis.

## Reproducible demonstrations and research audit

Raw FITS data are deliberately excluded from Git to avoid committing multi-megabyte observations. Download scripts, source links, SHA-256 checksums, analysis code, compact JSON results, and generated figures are kept in this repository; see [`data/SOURCES.md`](data/SOURCES.md). Run the appropriate script before reproducing a result:

- **M13 image smoke test:** [`data/demo/m13/README.md`](data/demo/m13/README.md). The sample frames are from the Astropy FITS tutorial and span only about 47 seconds. [Preview](docs/assets/m13-demo-frame.png).
- **WASP-126 b positive control:** [`data/demo/tess/README.md`](data/demo/tess/README.md). The BLS run recovered a known planet, not a new one.
- **TIC 4206066 targeted re-analysis:** [`data/research/tic4206066/README.md`](data/research/tic4206066/README.md) and [`follow-up audit`](data/research/tic4206066/followup-audit.md). We recovered the previously reported ~3.1828-day signal in a targeted search. For the separate published ~11.13-day signal, the initial simple BLS missed it; a post-hoc test across ten detrending/flux settings found local periods clustered near 11.1327 days, while depths/durations varied and control tests were nonzero. This is not a blind or calibrated significance test, and neither signal is confirmed as a planet. [Signal A](docs/assets/tic4206066-signal-a-phase-folded.png) · [exploratory signal B](docs/assets/tic4206066-signal-b-exploratory.png).
- **Full research log and provenance:** [`docs/research-log.md`](docs/research-log.md).

Set up the pinned environment and rerun the repository's stored results with one command:

```bash
make setup
make reproduce
```

`make reproduce` downloads the ignored raw FITS inputs, checks their SHA-256 sums, runs the test suite, redoes the leave-one-sector-out and signal-B sensitivity checks, runs masked median/biweight/GP analyses plus injection recovery, shift-null and TLS checks, and regenerates the figures/results. You can run the individual scripts directly for faster iteration. Raw FITS files remain excluded from Git.

The TIC 4206066 FITS products currently come from a public GitHub mirror, not from a fresh direct MAST query. Sector 110 was not downloaded or analysed here; see the audit for the exact limitation and next steps. The audit also links to public upstream pixel-localization/difference-image analyses, which this workspace did not independently reproduce.

## Tests and review hygiene

```bash
make test check
```

GitHub Actions runs the pinned Python 3.11 environment for every pull request and pushes to `main`. The pull-request template asks for an independent scientific/code review; CI cannot substitute for human review, and repository branch protection must be enabled by a maintainer if review is to be enforced before merge.

## Project scope and naming

The repository supports exploratory research and reproducibility. It does not establish discovery priority or naming eligibility. Exoplanet naming/validation and minor-planet designation are governed by separate community processes; no naming claim is made by these analyses.
