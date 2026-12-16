# Independent AI / human review brief: TIC 4206066 robustness extension

## Review scope

Review the **analysis design, implementation, interpretation, and reproducibility** in this repository. This is an exploratory re-analysis of already reported transit-like signals around TIC 4206066, not a discovery claim. Do not treat either signal as a confirmed planet.

Please distinguish:

1. what this repository measured itself from
2. results merely reported in the upstream public pixel-audit repository, which this workspace has **not** independently reproduced.

## Start here

- [`data/research/tic4206066/README.md`](../data/research/tic4206066/README.md) — target history, baseline A/B analyses, limitations, and extension findings.
- [`data/research/tic4206066/robustness-results.json`](../data/research/tic4206066/robustness-results.json) — full machine-readable outputs for masked detrending, odd/even/secondary depths, 36 injection trials, the shift-null experiment, and TLS.
- [`scripts/analyze_tic4206066_robustness.py`](../scripts/analyze_tic4206066_robustness.py) — the detrending/injection/legacy-null analysis.
- [`scripts/analyze_tic4206066_event_level.py`](../scripts/analyze_tic4206066_event_level.py) and [`event-level-diagnostics.json`](../data/research/tic4206066/event-level-diagnostics.json) — fixed-ephemeris event depths and light-curve auxiliary-column checks; these are not TPF localization.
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

`make reproduce` downloads ignored FITS inputs, checks `data/SHA256SUMS`, runs tests and the analyses, then regenerates the figures. Local verification for this update: **32 tests passed**, including Astropy BLS, Wotan, and event-audit unit cases; `make reproduce` also completed. Raw FITS files are intentionally not committed; the results JSON, analysis source, provenance notes, and figures are committed.

## Critical limitations first

- The local light curves are a public GitHub mirror, not a fresh MAST download: S06/S32 are SPOC `PDCSAP_FLUX`; S98 is QLP `DET_FLUX`. FITS inspection confirmed `DET_FLUX` is a column in the local QLP product; `CROWDSAP`/`FLFRCSAP` are present in SPOC headers but not in the inspected QLP headers. These products use different processing and are not directly interchangeable. SHA-256 checks confirm identity with the repository-pinned mirror files only.
- We have not established from the original report which sectors were used for each published claim. Do not call S98 an independent replication without checking that report. No S110 data or local TPF cube is available. We computed only low-power event-minus-local-baseline differences from auxiliary columns embedded in the SPOC/QLP light curves; there is still no pixel-level centroid localization or difference-image result.
- The shift-null in the current results is **not an inferential false-alarm calibration**: it shifts already detrended flux/error, interpolates over A, uses a post-hoc narrow period window, and does not rerun the full raw-to-search pipeline. It also uses a coarse 401-period grid (0.001 d spacing), whereas the duration/baseline criterion in the preregistered follow-up implies about 10,618 periods even for 10.9–11.3 d, and about 1,086,663 periods for the proposed 0.5–20 d range. Its zero exceedances and plus-one estimate 1/2001 are retained only as a diagnostic of that specific coarse procedure; do not report this as a p-value/FAP for the candidate.
- Injection/recovery is optimistic in two ways: existing A/B dips are interpolated before injections, and the injected windows are supplied as detrending masks; the local period grid is centered on the true injected period (301 points across ±0.5%, so the injected period is guaranteed to be on the grid). Both injected and fitted signals are boxes. The 36 trials (three phases, three periods, four depths) cannot support general completeness estimates. They are sensitivity checks only.
- TLS on the combined, highly gapped baseline returned 11.1617 d, SDE 3.62, no finite package FAP, and 225/231 predicted transits without data. Treat the TLS comparison as exploratory and potentially unreliable on this disjoint baseline.

## Measurements for context—not validation

- The fixed published B ephemeris used by the robustness analysis is P = **11.132745380039134 d**, T0 = **4000.8658739613074 BTJD**, duration = **0.045 d**. The 878–1,013 ppm range is measured at this fixed ephemeris over 13 masked detrending configurations; formal errors do not include red-noise or model-selection uncertainty.
- The newly executed target-only preregistered 0.5–20 d search used 1,086,663 periods and 10 durations with unmasked 1-day Wotan biweight detrending. Its maximum is the known A-like signal at 3.182775 d (398 ± 26 ppm formal; SDE 32.72). It is descriptive only: the effective duration returned by Astropy's fast method is 0.0805 d, slightly beyond the 0.080 d input bound, and no matched-star/null comparison was possible. Full details and the duration caveat are in [`preregistered-search-results.json`](../data/research/tic4206066/preregistered-search-results.json).
- The separate phase-folded exploratory plot uses a post-hoc fit, P = **11.132725491136393 d**, T0 = **1473.734568877046 BTJD**. It is close to, but not the same as, the published ephemeris; the extrapolated transit-time difference near S98 is about 3.8 minutes. Label it as a local post-hoc fit, not independent confirmation.
- At the 1-day Wotan biweight setting, with B windows masked by 0.025 d and 10-minute bins, fixed-published-ephemeris sector checks are:

  | Sector/product | Depth ± formal error (ppm) | Predicted events covered | In-transit binned points | Gap/edge note |
  |---|---:|---:|---:|---|
  | S06 SPOC PDCSAP | 922 ± 125 | 2/2 | 3 | No predicted window crosses a gap or sector edge |
  | S32 SPOC PDCSAP | 862 ± 109 | 2/3 | 12 | One predicted event falls in a data gap; none at sector edge |
  | S98 QLP DET_FLUX | 1,015 ± 116 | 3/5 | 20 | Two predicted events fall in gaps; none at sector edge |

  These are BLS formal errors, not red-noise-inflated uncertainties. The small event counts and pipeline differences limit interpretation.
- An additional fixed-ephemeris event-level audit (source commit `9224194`) uses raw SPOC centroid/position and QLP `SAP_X/Y`/background columns, without TPFs. Usable flux events show local-baseline biweight depths of about 1,004 ± 157 ppm (S06; 2 points), 670 ± 159 and 930 ± 158 ppm (S32; 6 points each), and 934 ± 191, 1,157 ± 183, and 881 ± 313 ppm (S98; 20, 20, and 8 points). Other predicted events fall in gaps or have too few cadences. The S98 trend fit emitted a warning that a segment had fewer than five unmasked samples and its transit mask was ignored; event depths there are especially exploratory. Measured in-minus-local centroid/position differences were no larger than about 0.75 times the local robust scatter (largest: S98 SAP_X at one event), with no coherent direction across events. This is not a significance test or proof of on-target origin; PSF centroids are missing/NaN in the usable event windows, and no pixel difference imaging was possible. Raw-local and biweight event depths are both recorded in the JSON.
- The v2 implementation of `src/skytrack/robustness.py` and its tests was introduced in commit `f6fd3a3dc245e11c1b098193df215bcb699fa7a8` (module SHA-256 `6fd3b8b42f5add6f23dc9f85f81f1e1bdb5e32b0389e3bff1d860e776e0e5844`); the module is unchanged in the later result-generating commit `9224194`. The robustness and event-level JSONs record `922419496deb81188927d1880107c9230e376a34` as their analysis-source commit and include input hashes/metadata. The v2 injection counts remain: at 250 ppm, 3/3, 2/3, 0/3 for 3.182787, 5.0, 11.132745 d; at 500 ppm, 3/3, 3/3, 2/3; at ≥1,000 ppm, all tested phases recovered. These are optimistic sensitivity diagnostics, not completeness or FAP estimates.
- The follow-up protocol was first committed at `9b80d1c`; its current null-design revision was committed at `dc966a3055200efc7be6d5b60e3fda6b63cb4eb2` before any new null execution. It preregisters a dense 0.5–20 d search, ≥200 matched same-camera/CCD control stars, and ≥10,000 block-bootstrap draws resampling controls' raw quality-filtered flux and rerunning the complete pipeline, alongside randomized injection-grid phase and a maskless primary injection arm. The protocol explicitly says the 10,000 resamples do not increase independent-control tail resolution. None of these revised null/control or new injection analyses has been run.
- Existing v2 tests and `make reproduce` passed on commit `f6fd3a3`; the new protocol is not itself a completed analysis. No result from its proposed null/control study is claimed.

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
