# Independent AI / human review brief: TIC 4206066 robustness extension

## Review scope

Review the **analysis design, implementation, interpretation, and reproducibility** in this repository. This is an exploratory re-analysis of already reported transit-like signals around TIC 4206066, not a discovery claim. Do not treat either signal as a confirmed planet.

Please distinguish:

1. what this repository measured itself from
2. results merely reported in the upstream public pixel-audit repository, which this workspace has **not** independently reproduced.

## Start here

- [`data/research/tic4206066/README.md`](../data/research/tic4206066/README.md) — target history, baseline A/B analyses, limitations, and extension findings.
- [`data/research/tic4206066/robustness-results.json`](../data/research/tic4206066/robustness-results.json) — full machine-readable outputs for masked detrending, odd/even/secondary depths, 36 injection trials, the shift-null experiment, and TLS.
- [`scripts/analyze_tic4206066_robustness.py`](../scripts/analyze_tic4206066_robustness.py) — the end-to-end analysis that generated the results.
- [`src/skytrack/robustness.py`](../src/skytrack/robustness.py) — reusable detrending, masking, injection, event-depth, and recovery helpers.
- [`src/skytrack/transit.py`](../src/skytrack/transit.py) and [`src/skytrack/cli.py`](../src/skytrack/cli.py) — BLS/TLS implementation and CLI.
- [`docs/research-log.md`](research-log.md) — research history and provenance.
- [`requirements-lock.txt`](../requirements-lock.txt), [`Makefile`](../Makefile), and [CI workflow](../.github/workflows/ci.yml) — pinned environment and reproducibility path.
- [`docs/assets/tic4206066-detrending-depth-sensitivity.png`](assets/tic4206066-detrending-depth-sensitivity.png) — plot of fixed-ephemeris depth by detrending method/window.

## Reproduction

On Python 3.11 with network access to the documented GitHub data mirrors:

```bash
make setup
make reproduce
```

`make reproduce` downloads ignored FITS inputs, checks `data/SHA256SUMS`, runs tests and the analyses, then regenerates the figures. Local verification for this update: **29 tests passed**, including Astropy BLS and Wotan integration cases, and the complete `make reproduce` target completed. Raw FITS files are intentionally not committed; the results JSON, analysis source, provenance notes, and figures are committed.

## Results that need critical review

- Masked median, biweight, and fixed-scale low-rank Matérn-3/2 GP reductions yield fixed-ephemeris B depths from about **878 to 1,013 ppm**. These formal errors do not capture detrending/model uncertainty.
- Odd/even and half-phase box estimates vary with detrending. Uneven event coverage, red noise, and lack of a full binary/planet model limit interpretation.
- Injection/recovery uses 36 deterministic injections (three phase placements at each of three periods and four depths). Previously reported A and B windows are interpolated over in the baseline before injection; injected windows are masked during the 1-day biweight trend fit. At 250 ppm the recovery counts were 3/3, 2/3, 0/3 at the three periods; at 500 ppm they were 3/3, 3/3, 2/3; at ≥1,000 ppm they were 3/3 in every tested cell. Recovery estimates sensitivity only. It is not an FAP and three phases per cell are a very small sample. The v2 helpers also cover mixed cadences/explicit segments, local-baseline odd-even/secondary estimates with scatter-based error inflation, trapezoid injection, depth retention, random campaigns, and Wilson intervals.
- The local B test uses a **post-hoc 10.9–11.3 d period window** and four durations. In 2,000 circular-shift realizations, the maximum observed power was 69.51 at 11.133 d, with zero null maxima at least as large; the plus-one conditional estimate is p ≈ **0.0005** for this particular shift null (the minimum possible with 2,000 draws). It is not a calibrated global/survey-wide FAP. Review whether independent run-wise circular shifts preserve a defensible null, how interpolation over A changes it, whether broader period trials or other noise models are required, and whether the result should be reported more conservatively.
- TLS on the combined, highly gapped baseline returned 11.1617 d, SDE 3.62, no finite package FAP, and 225/231 predicted transits without data. Review the package API/field interpretation, missing-data behavior, and whether TLS is an appropriate comparison on this disjoint baseline.
- No direct MAST query or Sector 110 analysis was performed. The local mirror contains S06/S32/S98 products only.
- No target-pixel cube/TPF is stored here, so this project did not compute centroid shifts or difference images and did not test a nearby Gaia source as an eclipsing binary.

## External pixel audit — do not conflate with local measurements

The public upstream repository at commit [`cdf5404`](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification/tree/cdf5404) contains independently produced PRF/difference-image localization and aperture-pixel re-check material. Its [pixel-localization README](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification/blob/cdf5404/data/zenodo/part2/06_pixels_localisation/README.md) reports approximate offsets for A using S32/S98 and B using S98 only, and characterizes an S32 B aperture pattern as a detrending/pointing-drift artifact. The underlying TPF/TESScut cubes are **not included** in that repository snapshot. This brief does not claim those findings were reproduced or independently verified by Skytrack.

## Requested reviewer questions

1. Is the shift-null generation scientifically defensible for these sparse, gapped sectors? What null ensemble and search-wide trial accounting would be needed before any global significance statement?
2. Are signal removal, injection timing, masking, uncertainty propagation, and recovery criteria implemented without leakage or self-injection?
3. Are the GP and Wotan biweight reductions correctly described and appropriately tested? Are the 13 configurations and depth plot sufficient to expose model sensitivity?
4. Are the odd/even, half-phase, and TLS quantities interpreted without overclaiming? Are TLS `depth`, SDE, and FAP fields handled correctly for this version?
5. What independent observations are needed to settle S110 availability and perform target-pixel/centroid/difference-image vetting?
6. Are provenance, dependency pinning, workflow behavior, and one-command reproduction adequate?

## Suggested prompt for an independent AI reviewer

> Review this repository's TIC 4206066 robustness extension as a skeptical scientific-software reviewer. Read the files listed above, inspect the implementation rather than accepting the prose, and identify concrete code defects, invalid statistical assumptions, leakage, incorrect TLS API interpretation, missing tests, or unsupported claims. Separate confirmed local computations from external upstream reports. Do not claim a planet discovery. Prioritize high-impact issues and cite exact file/function/line locations. In particular, assess the circular-shift null, its narrow post-hoc window, the injection baseline/removal logic, detrending masks, GP approximation, odd/even coverage, TLS handling of long gaps, and the unperformed MAST/TPF checks. If no issue is found in a category, say so; do not invent results or silently assume missing data were checked.
