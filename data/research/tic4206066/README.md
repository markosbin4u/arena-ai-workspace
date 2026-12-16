# TIC 4206066: targeted analysis of reported transit-like signals

> **Status:** TIC 4206066 (also StKM 1-561) is an existing public research target. This repository re-analyses published signals; it does not claim a new discovery. Neither signal discussed below is confirmed as a planet.

## Target and data provenance

The target's approximate reported sky position is RA 05h 23m 26.36s, Dec −01° 19′ 37.1″ (ICRS/J2015.5). These are the host-star coordinates, not an independently measured three-dimensional position of a candidate object.

The three local FITS light curves correspond to TESS Sectors 6 and 32 (SPOC) and Sector 98 (QLP). They were obtained from the public GitHub mirror [`xaviercallens/TIC4206066-Exoplanet-Verification`](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification), not fetched directly from MAST in this workspace. Raw FITS files are excluded from Git; [`scripts/download_tic4206066_data.sh`](../../../scripts/download_tic4206066_data.sh) downloads them again from that mirror.

## Signal A: targeted recovery near 3.1828 days

The published report identifies an unconfirmed transit-like signal at about 3.182785 days. We first checked the BLS implementation against the known WASP-126 b signal, then searched the already-published 3.10–3.27-day period window for TIC 4206066. This is a **targeted replication**, not a blind discovery.

With separate per-file normalization, quality-flag filtering, and 10-minute binning, the combined run returned:

- 16,465 usable cadences; 8,707 points after binning; 2,577.55-day time span across the three input products
- Period: **3.18278721 days**
- Epoch: **BTJD 1468.421819**
- Box duration: **0.08 days**
- Transit depth: **437 ppm**
- Depth / fitted uncertainty: **16.89**

The published period is about 3.182785 days and the reported depth is about 500 ppm. The close result is a computational recovery of an already reported signal. It does **not** establish that the signal is planetary, that it occurs on the catalogued target rather than a blended or companion star, or that it is astrophysical rather than systematic.

![Phase-folded data for reported signal A](../../../docs/assets/tic4206066-signal-a-phase-folded.png)

The plot uses the local BLS-selected ephemeris and 10-minute phase bins. It is a visualization of the same targeted data—not an independent validation. Sector products and depths differ, and blend/systematic explanations remain open.

## Leave-one-sector-out recovery check

`scripts/validate_tic4206066.py` fits the known narrow period range using two sectors and measures the predicted signal in the held-out sector. The refined-period results in `leave-one-sector-out.json` are:

| Held-out sector | Training period (days) | Held-out depth (ppm) | Depth SNR | Covered / predicted transit windows |
|---|---:|---:|---:|---:|
| S06 | 3.18278003 | 438.2 ± 47.8 | 9.16 | 6 / 7 |
| S32 | 3.18277426 | 494.6 ± 39.9 | 12.41 | 8 / 8 |
| S98 | 3.18276190 | 305.8 ± 48.0 | 6.37 | 10 / 16 |

This is a simplified, targeted hold-out on archival sectors already examined; it is **not** a blind test, a calibrated false-alarm calculation, or the published Sector 110 pre-registration. Sector 98 has different pipeline/flux processing and a notably shallower measured held-out depth.

Re-run it with:

```bash
.venv/bin/python scripts/validate_tic4206066.py
```

## Signal B: published ~11.13-day signal not recovered by our simplified BLS

A later public audit documents a second, unconfirmed transit-like signal, with a published period near **11.132745 days** and a model depth near **1,092 ppm**. Our initial simplified BLS scan peaked near 11.161 days. A broader sensitivity test then tried five running-median windows (0.5–2 days) and two QLP flux columns, searching the literature-informed 10.9–11.3-day window. The strongest local period stayed between **11.132725 and 11.132784 days** in all ten combinations, while depths varied from **807 to 994 ppm** and durations from **0.0385 to 0.049 days**. In the 1-day DET_FLUX case, fixed-ephemeris depths were 896 ± 125 ppm (S06; only 3 binned in-transit points), 815 ± 109 ppm (S32), and 863 ± 116 ppm (S98); QLP SAP_FLUX gave 824 ± 310 ppm in S98. Phase-offset and mirrored-flux controls were lower, but nonzero; these are diagnostics, not a calibrated false-alarm test. This makes the period repeatable across these particular reductions, but the search is post-hoc and restricted, and it does not establish a planet. A separate non-peer-reviewed audit page reports its own blind search also found B; we have not reproduced its pipeline or null tests. See [`followup-audit.md`](followup-audit.md), `secondary-detrended-result.json`, the [exploratory phase-folded figure](../../../docs/assets/tic4206066-signal-b-exploratory.png), and the [reproducible script](../../../scripts/explore_tic4206066_secondary.py).

The upstream audit lists unresolved false-positive questions for signal B, including the possibility of a nearby/companion host and uncertain signal linking. It remains a candidate claim, not a confirmed planet.

## Gaia and blending audit

A Gaia DR3 cone table distributed with the upstream public audit contains target source `Gaia DR3 3220388198192519424` (G = 10.513, parallax 28.0750 ± 0.0176 mas, RUWE 1.214, astrometric excess-noise significance 15.76). The DR3 table lists a neighbor 11.06 arcsec away (G = 18.746); a rough Gaia-G flux-ratio calculation gives an upper limit of roughly 509 ppm for a total eclipse of that faint source. This is only a blending screen—not a TESS-band or aperture-throughput calculation, and not evidence that the neighbor is eclipsing. It is close enough in estimated brightness to the 437-ppm signal that blending cannot be dismissed here.

This workspace did not perform a direct Gaia DR4 query, a fresh MAST query, high-resolution imaging, or independent pixel-level localization sufficient to resolve all companion scenarios. See [`followup-audit.md`](followup-audit.md) for details and provenance.

## Sector 110 follow-up: not analysed here

The upstream GitHub repository contains prediction/dry-run files for the preregistered Sector 110 test but no light-curve product or observational outcome in the checked tree. Its convenience evaluation script refuses to substitute its own simplified rules for the registered protocol. We could not query or download MAST in this workspace, so we cannot determine whether the S110 product is publicly available now. No Sector 110 FITS file was opened or analysed here.

A valid follow-up is to query MAST directly, preserve file hashes, and execute the exact frozen pre-registration and pinned environment before inspecting alternative pipeline products. Do not substitute the local BLS scan for that registered decision test.

## Robustness extension: injection recovery, masked detrending, null shifts, and TLS

For an independent reviewer, start with the [review brief](../../../docs/independent-review-brief.md), which links the code, data products, questions, and a reusable AI review prompt.

`../../../scripts/analyze_tic4206066_robustness.py` adds a deliberately limited follow-up on the available S06/S32/S98 light curves. The exact configuration grid and per-trial values are in [`robustness-results.json`](robustness-results.json); the depth-sensitivity plot is [here](../../../docs/assets/tic4206066-detrending-depth-sensitivity.png).

- **Fixed-ephemeris masked detrending:** the ephemeris is P = **11.132745380039134 d**, T0 = **4000.8658739613074 BTJD**, duration = **0.045 d**, attributed to the published B-candidate report linked above. We have not yet established which sectors in that report support each claim; our S06/S32/S98 products must not be called independent replication without that source audit. Predicted B windows were masked with a 0.025-day margin while fitting trends. Depth at the fixed ephemeris ranged from **878 to 1,013 ppm** across 13 median, biweight, and fixed-scale low-rank GP reductions. This method dependence remains substantial; formal errors are conditional on each fit and exclude detrending/model-selection and red-noise uncertainty.
- **Per-sector fixed-ephemeris check (1-day Wotan biweight, 0.025-day B mask margin, 10-minute bins):** S06 SPOC PDCSAP = **922 ± 125 ppm**, 2/2 predicted events covered, 3 in-transit binned points; S32 SPOC PDCSAP = **862 ± 109 ppm**, 2/3 events covered, 12 points (one event in a gap); S98 QLP DET_FLUX = **1,015 ± 116 ppm**, 3/5 events covered, 20 points (two events in gaps). No predicted event window crossed a sector edge in this check. Errors are Astropy BLS formal errors, not red-noise-inflated uncertainties. FITS headers give S06 `CROWDSAP=0.99504185`, `FLFRCSAP=0.92497361`; S32 `CROWDSAP=0.99290729`, `FLFRCSAP=0.92179704`. The inspected QLP product contains `DET_FLUX` and `SAP_FLUX` columns but no `CROWDSAP`/`FLFRCSAP` cards; QLP's correction is not directly interchangeable with SPOC PDC processing.
- **Plot ephemeris distinction:** the separate exploratory phase-fold plot uses a post-hoc fit P = **11.132725491136393 d**, T0 = **1473.734568877046 BTJD** on the available light curves. The resulting transit time near S98 differs by about 3.8 minutes from the published ephemeris. It is not an independent confirmation.
- **Odd/even and half-phase checks:** these are now computed for every detrending setting. For the 1-day biweight reduction, the odd/even depths were about **1,047 ± 115 ppm** and **871 ± 83 ppm** (difference about 1.2σ); the half-phase depth was about **103 ± 63 ppm**. The one-day GP reduction gives an odd/even difference of ~1.6σ. The updated errors are referenced to a local out-of-event baseline and inflated when robust scatter exceeds the quoted errors; they remain simple diagnostics, not a robust EB/planet verdict. Only a small, uneven number of in-transit points contribute, so these are diagnostic box estimates, not validated significance tests.
- **Injection recovery:** 36 box-transit injections (three phases per period/depth) were added after interpolating over the reported A and B events, then passed through 1-day biweight detrending with the injected windows masked. Recovery search used 301 linearly spaced periods centered on each injected period over ±0.5%; thus the true period was guaranteed to lie on the grid. Together with the injected-window masks and box-only injection/fitting, this is optimistic. At 250 ppm, recovery was 3/3 for 3.1828 d, 2/3 for 5 d, and 0/3 for 11.1327 d; at 500 ppm, 3/3, 3/3, and 2/3; at ≥1,000 ppm, 3/3 in each tested cell. Three phases per cell are too few for general completeness claims. This is a sensitivity diagnostic, not an FAP.
- **Exploratory shift-null comparison:** the archived 2,000 realizations shift already-detrended flux/error after interpolating over A; they do not rerun the full raw-to-search pipeline. The BLS maximum uses only 401 periods from 10.9–11.3 d (ΔP=0.001 d) and four durations. Zero exceedances yields a plus-one value of 1/2001 for that coarse, post-hoc procedure; it is **not** a candidate p-value or calibrated FAP. Do not use it as inferential evidence.
- **TLS alongside BLS:** combined S06/S32/S98 TLS returned **11.1617 d**, SDE **3.62**, fitted depth ~555 ppm and a ~0.0144-day duration—not the reported B ephemeris. TLS returned no finite FAP (`NaN`, serialized as `null`) and marked **225 of 231** expected transit windows as uncovered because the combined time baseline contains long gaps. Treat this comparison as exploratory and potentially unreliable on the disjoint baseline.
- **Event-level auxiliary-column check:** [`event-level-diagnostics.json`](event-level-diagnostics.json), generated by [`analyze_tic4206066_event_level.py`](../../../scripts/analyze_tic4206066_event_level.py), reports fixed-ephemeris event depths and in-minus-local differences in SPOC `MOM_CENTR`/`POS_CORR` and QLP `SAP_X/Y`/`SAP_BKG`. Values are small relative to local robust scatter and show no coherent shift across events, but sparse coverage, a warning that a S98 segment ignored its transit mask, and no red-noise calibration make this descriptive only. PSF centroid columns are not usable in the event windows. This is not TPF localization.
- **Still unavailable locally:** no raw target-pixel files were present, so no centroid image or difference-image analysis was possible, and we did not test whether a Gaia neighbour is an eclipsing binary. The only direct Gaia work remains the earlier DR3 contamination screen.

### Preregistered broad target-only search (2026-12-15)

The target-only statistic was run using the implementation lock in [`tic4206066-followup-protocol.md`](../../../docs/research/tic4206066-followup-protocol.md), via [`analyze_tic4206066_preregistered_search.py`](../../../scripts/analyze_tic4206066_preregistered_search.py). Reproduce it with `make tic4206066-preregistered-search`. The input FITS files passed their individual repository SHA-256 checks.

- The run used 16,465 quality-zero, finite, positive-flux/error cadences from S06/S32/S98; flux columns were SPOC `PDCSAP_FLUX` for S06/S32 and QLP `DET_FLUX` for S98. Each product was normalized separately and detrended with an unmasked 1-day Wotan biweight. No data were binned.
- The geometric grid covered 0.5–20 days with **1,086,663 periods** and 10 durations from 0.035 to 0.080 d. The full-range maximum is at **3.182775 d**, depth **398 ± 26 ppm** formal, and SDE **32.72**. This is near the already reported 3.18-day signal A; it is a target-only, literature-informed reanalysis, not an independent discovery or calibrated significance. The fixed search statistic does not evaluate B in isolation.
- The maximum's coverage is 24 events with data and 425 in-transit cadences pooled across sectors: S06 6/7 events and 22 cadences (one event in a gap); S32 8/8 and 91; S98 10/16 and 312 (six events have no in-transit samples; eight predicted windows touch identified gaps). No event crosses a sector edge under this coverage check.
- **Duration implementation caveat:** Astropy's default fast BLS method returned an effective best duration of **0.0805 d**, slightly above the protocol's 0.080 d upper trial bound. The output flags this; treat the reported duration/power as implementation-level diagnostics, not proof that the exact upper boundary was evaluated literally. This does not change the reported trial grid or create a significance estimate.
- **Null gate:** zero matched control stars and zero bootstrap realizations were processed. The available mirror/downloader supplies only the target's S06/S32/S98 products; no same-camera/CCD, magnitude-matched raw controls or direct MAST retrieval were available here. Following the preregistered stop rule, the matched-star comparison and 10,000 block-bootstrap runs were not substituted or simulated. No p-value/FAP is reported. Obtain and hash the matched raw products before continuing.

Machine-readable output: [`preregistered-search-results.json`](preregistered-search-results.json). Its `analysis_source_commit` identifies the code version used to generate it.

### Public upstream pixel-vetting results (not reproduced here)

During this follow-up, the public verification repository was checked at commit [`cdf5404`](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification/tree/cdf5404). It contains a detailed, separately produced difference-image/PRF localization audit and a later aperture-pixel re-check, but explicitly does **not** include the underlying TESScut cubes/TPFs. Its README reports the 3.18-day source position near (+5.3 ± 2.7, +0.2 ± 2.4) arcsec from the target from S32/S98, and the 11.13-day source near (+1.2 ± 2.3, −1.0 ± 3.1) arcsec from S98 only; it excludes S06 difference images because of nearby momentum dumps. The same upstream README describes its later S32 aperture re-check as finding the B off-target pattern to be a detrending/pointing-drift artifact, with little or no coherent aperture-depth signal. These are **external reported analyses**, not results independently reproduced by Skytrack, and should be reviewed against their stated versions, inputs, and caveats before reuse. See the upstream [pixel-localization README](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification/blob/cdf5404/data/zenodo/part2/06_pixels_localisation/README.md) and its [T8 re-check outputs](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification/tree/cdf5404/data/zenodo/part2/06_pixels_localisation/from_T8_pixel_recheck/out).

The same upstream revision contains only S06/S32/S98 target light-curve FITS products; it has no S110 FITS file. We did not perform a fresh MAST query in this run, so Sector 110 availability remains unverified here. A real outside-the-sample replication still requires obtaining the registered S110 product directly from MAST and following the frozen preregistration exactly.

## Reproduce the signal A search

```bash
./scripts/download_tic4206066_data.sh
.venv/bin/skytrack transit \
  data/research/tic4206066/hlsp_tess-spoc_tess_phot_0000000004206066-s0006_tess_v1_lc.fits \
  data/research/tic4206066/hlsp_tess-spoc_tess_phot_0000000004206066-s0032_tess_v1_lc.fits \
  data/research/tic4206066/hlsp_qlp_tess_ffi_s0098-0000000004206066_tess_v01_llc.fits \
  --min-period 3.10 --max-period 3.27 --frequency-factor 1 \
  --output data/research/tic4206066/combined-result.json
```

The narrow period window is intentional because the signal was already published. A genuine blind search would need to search many targets and periods, correct for the number of trials, compare with official/community catalogs, and pass independent vetting. No discovery or naming claim is made here.

## References

- Candidate report and public data/code deposit: [Zenodo record 10.5281/zenodo.22967456](https://doi.org/10.5281/zenodo.22967456) and [data deposit 10.5281/zenodo.22967099](https://doi.org/10.5281/zenodo.22967099).
- Sector 110 pre-registration: [Zenodo record 10.5281/zenodo.23175179](https://doi.org/10.5281/zenodo.23175179).
- Public source mirror: [`xaviercallens/TIC4206066-Exoplanet-Verification`](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification).
