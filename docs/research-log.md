# Research log and provenance

**Last updated:** 2026-12-15 (UTC)
**Project branch:** `arena/1b5e5a92-arena-ai-workspace`
**Purpose:** preserve what has actually been tested, which data/tools were used, and what conclusions are and are not supported.

## Executive summary

This repository is a software prototype plus a small set of reproducible astronomical-data demonstrations. **It has not discovered or confirmed any new planet, exoplanet, or solar-system body.** The main current research target, TIC 4206066 (StKM 1-561), already has published candidate signals. Our ~3.1828-day analysis is a targeted re-analysis of that published claim. A simplified BLS run did not reproduce the separate published ~11.1327-day signal. Sector 110 and target-specific Gaia DR4 checks have not been performed in this workspace.

## Project components and methods

### Moving sources in aligned images

`src/skytrack/core.py` reads FITS and common image formats, estimates background/noise, detects local peaks, and links detections between images with a simple approximately linear pixel-space track. It can read WCS metadata when present. It does not calibrate WCS, register images, model orbits, query known-object catalogs, or automatically download survey observations.

### Transit-like events in light curves

`src/skytrack/transit.py` uses Astropy's Box Least Squares algorithm on FITS time series. It supports multiple sectors, selected flux columns, quality filtering, per-product normalization, trend handling for non-PDCSAP flux, and optional time binning. A BLS peak is a screening result, not a planet validation; the current tool does not compute a robust survey-wide false-alarm probability or fully model astrophysical false positives.

## Experiments and results

### 0. Initial distant-solar-system-object literature scan

We reviewed published IRAS/AKARI cross-match proposals described as possible Planet Nine candidates, alongside the general NASA summary of the Planet Nine hypothesis. These are **published candidate associations, not confirmed discoveries by this project**. A small number of infrared detections at separated epochs do not by themselves provide a secure orbit, identity, or location for a new planet. No new survey archive data were downloaded for a blind Planet Nine search, and no orbital fit or independent astrometric follow-up was performed. The planetary hypothesis remains unconfirmed.

References: [IRAS/AKARI candidate study](https://arxiv.org/abs/2504.17288), [related study](https://arxiv.org/abs/2506.12854), and [NASA Planet X overview](https://science.nasa.gov/solar-system/planet-x/).

### 1. M13 image-sequence smoke test

- **Data:** five real FITS exposures from the Astropy FITS tutorial, spanning about 47 seconds.
- **Command:** see [`data/demo/m13/README.md`](../data/demo/m13/README.md).
- **Result:** 59, 56, 51, 52, and 59 detections; zero linked moving-source candidates under the tested settings.
- **Interpretation:** only a software smoke test. The short baseline and lack of a WCS solution make these data unsuitable for a distant-planet search. Zero tracks do not imply that no planet exists.
- **Preview:** [`docs/assets/m13-demo-frame.png`](assets/m13-demo-frame.png). This is a simple display stretch of one frame, without astrometric calibration.

### 2. WASP-126 b positive control

- **Data:** TESS Sector 1 light curve for TIC 25155310, known to host WASP-126 b.
- **Search:** BLS over 0.5–10 days.
- **Result:** 18,103 usable cadences over 27.879 days; P = 3.28885279 days, epoch = 1327.520649 BTJD, duration = 0.12 days, depth = 6,679.34 ppm, depth SNR = 128.4.
- **Interpretation:** approximate recovery of a known planet used to test the code. This is not a new discovery.
- **Result JSON:** [`data/demo/tess/wasp126-b-result.json`](../data/demo/tess/wasp126-b-result.json).

### 3. TIC 4206066 published signal A

- **Data:** Sector 6 and 32 SPOC light curves and Sector 98 QLP light curve. These files were copied from a public GitHub mirror of the verification project; they were **not verified against a fresh direct MAST download**.
- **Search:** intentionally narrow 3.10–3.27-day window, 10-minute binning, separate per-product normalization.
- **Result:** 16,465 usable cadences, 8,707 binned points, 2,577.55-day span; P = 3.18278720996 days; epoch = 1468.421818877 BTJD; duration = 0.08 days; depth = 437.42 ppm; depth SNR = 16.89.
- **Interpretation:** targeted computational recovery of an already reported signal. The period window was selected based on the literature; this is not an independent blind discovery or calibrated false-alarm test.
- **Machine-readable result:** [`data/research/tic4206066/combined-result.json`](../data/research/tic4206066/combined-result.json).
- **Figure:** [`docs/assets/tic4206066-signal-a-phase-folded.png`](assets/tic4206066-signal-a-phase-folded.png). The phase fold uses the selected ephemeris and the same underlying sectors; it is descriptive, not independent confirmation.

### 4. TIC 4206066 leave-one-sector-out check

- The period was estimated from two known sectors in the literature's narrow search range, then the expected signal was measured in the third.
- Latest refined training periods are 3.18278003 d (hold out S06), 3.18277426 d (hold out S32), and 3.18276190 d (hold out S98).
- Held-out depths are 438.24 ± 47.85 ppm (S06), 494.58 ± 39.87 ppm (S32), and 305.76 ± 48.01 ppm (S98).
- **Interpretation:** this is targeted recovery on previously examined archive sectors, not a blind hold-out over an unseen observing season, not a full implementation of the author's registered protocol, and not proof of a planet. The lower S98 depth and different QLP processing merit caution.
- **Script/output:** [`scripts/validate_tic4206066.py`](../scripts/validate_tic4206066.py), [`leave-one-sector-out.json`](../data/research/tic4206066/leave-one-sector-out.json).

### 5. TIC 4206066 published signal B and failed local reproduction

- The public verification audit reports a second unconfirmed signal near P = 11.13274538 d, with a model depth around 1,092 ppm.
- Our initial broad three-sector BLS search peaked near 11.16131 d; a narrower 11.10–11.17-day search peaked near 11.16148 d. Sector-level results were inconsistent; the S06 baseline is too short for a robust 11-day period search.
- A post-hoc sensitivity run tested 0.5, 0.75, 1, 1.5, and 2-day running-median windows, each with QLP DET_FLUX and SAP_FLUX (SPOC PDCSAP for S06/S32), searching only 10.9–11.3 d. The strongest local periods stayed between 11.132725 and 11.132784 d across all ten combinations; depths ranged 807–994 ppm, durations 0.0385–0.049 d, nominal depth SNR 10.5–14.7. In the 1-day DET_FLUX case, fixed-ephemeris depths were S06 896 ± 125 ppm (two windows, only three binned transit points), S32 815 ± 109 ppm (two of three windows), and S98 863 ± 116 ppm (three of five); QLP SAP_FLUX gave S98 824 ± 310 ppm. The measured depth in the full published-ephemeris windows was 777–986 ppm; offset-phase depths were about −60 to +168 ppm; mirrored-flux maximum powers were lower but nonzero. This suggests local period stability across these particular reductions, but shape/depth and noise controls remain method-dependent. The range was literature-informed, transit masking was not used, and no multiple-trials or calibrated red-noise correction was applied; it is not a blind detection or planet validation.
- A separate, non-peer-reviewed audit page reports a blind-search B peak near 11.1327 days with different detrending, but we have not reproduced its event selection, null tests, or significance calibration.
- **Outputs:** [`secondary-signal-result.json`](../data/research/tic4206066/secondary-signal-result.json), [`secondary-narrow-result.json`](../data/research/tic4206066/secondary-narrow-result.json), [`secondary-detrended-result.json`](../data/research/tic4206066/secondary-detrended-result.json); analysis script [`explore_tic4206066_secondary.py`](../scripts/explore_tic4206066_secondary.py).
- **Secondary source:** [HERESY TIC 4206066 audit](https://www.heresylab.space/tic-4206066), checked 2026-12-15; it states it is an independent reduction, not the candidate author's pipeline.
- **Figure:** [`tic4206066-signal-b-exploratory.png`](assets/tic4206066-signal-b-exploratory.png); fold uses the local fitted ephemeris and is not independent confirmation.

### 6. Gaia DR3 and blending screen

A Gaia DR3 cone table included in the upstream public audit was inspected locally. The matching target source is `Gaia DR3 3220388198192519424`: G = 10.513, parallax = 28.0750 ± 0.0176 mas, RUWE = 1.214, astrometric excess-noise significance = 15.76. A simple inverse-parallax estimate gives about 35.6 pc / 116 light-years to the **star**, not to a transiting body.

A listed neighbor is 11.06 arcsec away (G = 18.746). A rough G-band total-eclipse dilution estimate is about 509 ppm, comparable in scale to the 437-ppm signal. This calculation does not model the TESS response or aperture throughput and does not establish that the neighbor is eclipsing. It only shows that blending cannot be dismissed from this quick screen. The upstream Gaia DR3 non-single-star tables inspected have no target row; that is not evidence that no unresolved companion exists. No target-specific Gaia DR4 query, high-resolution imaging, or definitive pixel-level localization was done here.

See [`data/research/tic4206066/followup-audit.md`](../data/research/tic4206066/followup-audit.md) for details and source caveats.

### 7. TESS Sector 110

The upstream GitHub project contains registered-test references, prediction files, and synthetic dry-run/self-test material. The latest repository commit visible in our check was dated 2026-10-11 and its workflow state was explicitly a dry run/awaiting data; synthetic pass/fail cases are not observations. Its fetch script queries MAST, but direct MAST access was not available in this workspace. We did not retrieve a Sector 110 FITS product or evaluate the preregistered observations.

**Current status:** We did not query MAST directly. A third-party audit page checked 2026-12-15 says Sector 110 has closed but the data are still not public on MAST, with no release date promised. Treat that as a secondary status report, not an official archive query; the observed outcome remains unknown here. The next valid step is to make a live MAST query, hash the approved product, and run the exact frozen pre-registration in its pinned environment before inspecting other products. Do not substitute our BLS tool or the upstream convenience runner for the registered analysis.

### 8. TIC 4206066 robustness, injection recovery, TLS, and pixel-vetting status

- **Masked detrending:** `scripts/analyze_tic4206066_robustness.py` recomputes normalized curves with the published B transit windows masked (0.025 d margin) during trend fitting. Five running-median windows and five Wotan biweight windows span 0.5–2 d; a fixed-scale, low-rank Matérn-3/2 GP uses 0.5, 1, and 2 d scales. The fixed-ephemeris depth spans **878–1,013 ppm**. This remains method-sensitive; formal depth errors are conditional and do not account for model-selection/red-noise uncertainty. Figure: [`tic4206066-detrending-depth-sensitivity.png`](assets/tic4206066-detrending-depth-sensitivity.png).
- **Odd/even and secondary box estimates:** at the 1 d biweight setting, odd and even depths are 1,047 ± 115 and 871 ± 83 ppm (difference ~1.2σ), and half-phase depth is 103 ± 63 ppm. At the 1 d GP setting the odd/even difference is ~1.6σ. Errors now use a local baseline and inflate for excess robust scatter, but coverage is still uneven. These are simple point-weighted box checks with uneven coverage, not calibrated EB vetting.
- **Injection recovery:** 36 box signals (three phase placements each at 3.182787, 5.0, and 11.132745 d; depths 250, 500, 1,000, and 1,500 ppm) were injected into the S06/S32/S98 cadence after interpolating over reported A and B windows. The injected windows were also supplied as masks during 1 d biweight flattening; a 301-point local period grid is centered on each true injected period, guaranteeing an on-grid trial. This makes the experiment optimistic both through masking and period-grid placement, in addition to using box injections/box fitting and only three phases. Counts are sensitivity diagnostics only, not a completeness curve and not an FAP. A maskless arm with randomized grid offset is specified in the preregistered follow-up protocol.
- **Shift-null diagnostic:** the archived 2,000-draw procedure circular-shifts already detrended flux/error after interpolation over A, then takes maximum BLS power on only 401 evenly spaced periods (10.9–11.3 d, ΔP=0.001 d) and four durations; it does not rerun raw preprocessing for each draw. Zero exceedances gives a plus-one statistic of exactly 1/2001 for this coarse procedure, but it is not a valid candidate p-value or calibrated FAP. The new protocol specifies the broader search and control-star comparison; do not interpret the existing shift result inferentially.
- **TLS comparison:** combined S06/S32/S98 TLS selected 11.161703 d, depth ~555 ppm, duration 0.01443 d, SDE 3.62, and no finite package FAP (serialized `null`). TLS also flagged 225/231 expected transits as lacking data due to the long, highly gapped combined baseline. This independent algorithm did not recover the published B ephemeris in this configuration; its SDE/FAP outputs are not astrophysical validation.
- **Direct S110 check:** the upstream GitHub source mirror was checked at commit `cdf5404` (2026-10-11). Its tracked target light curves remain S06/S32/S98; no S110 FITS product is present. No direct MAST query was made in this runtime, so current S110 availability/outcome remains unknown.
- **Auxiliary-column event audit:** after preregistering the procedure, `scripts/analyze_tic4206066_event_level.py` compared fixed-B event windows with local controls using SPOC `MOM_CENTR`/`POS_CORR` and QLP `SAP_X/Y`/`SAP_BKG`. Event-level differences were small relative to local robust scatter and not directionally coherent, but this is a descriptive light-curve-column check; the S98 trend fit warned that one segment ignored the transit mask, and no red-noise significance was calculated. PSF centroids were unavailable/NaN in usable windows. It does not establish source location.
- **Pixel-level follow-up:** this workspace has no TPF/TESScut cube and has not run pixel centroid/difference-image localization or a neighbor-eclipsing-binary test. The upstream repository provides separate PRF/difference-image and aperture re-check outputs, but those findings are external and not reproduced here. Its [pixel-localization README](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification/blob/cdf5404/data/zenodo/part2/06_pixels_localisation/README.md) reports approximate source offsets of (+5.3 ± 2.7, +0.2 ± 2.4) arcsec for A from S32/S98 and (+1.2 ± 2.3, −1.0 ± 3.1) arcsec for B from S98 only. It describes an S32 B aperture pattern as a detrending/pointing-drift artifact. These external claims require their own caveats and were not independently checked here.
- **Machine-readable output:** [`robustness-results.json`](../data/research/tic4206066/robustness-results.json). **Method:** [`analyze_tic4206066_robustness.py`](../scripts/analyze_tic4206066_robustness.py).
- **Preregistered target-only full-range search (2026-12-15):** after locking the processing details in the follow-up protocol, the 0.5–20 d target statistic was run on 16,465 quality-zero S06/S32/S98 cadences, with 1,086,663 period trials, ten durations, unmasked per-sector 1-day biweight detrending, and no binning. The maximum is P = 3.182775 d, depth 398 ± 26 ppm formal, SDE 32.72, near previously reported signal A. The effective duration returned by Astropy fast is 0.0805 d, slightly above the nominal 0.080 d trial ceiling; this is flagged as an implementation caveat. Coverage is 24 event windows with data and 425 in-transit cadences across sectors. Result JSON: [`preregistered-search-results.json`](../data/research/tic4206066/preregistered-search-results.json); source code commit recorded therein is `25a9693aef5fc81d8e82225d5d688bf029b9ed35`. No control stars or bootstrap nulls were processed, so this target-only peak has no p-value/FAP.

### 9. TOI-270 d known-planet positive control

- Three pinned SPOC PDCSAP light curves for TIC 259377017 (S03–S05) were downloaded from the GitHub mirror at commit `59c1e3c25270c696d6f106d2e6c29989cd3d91f2` and checked against SHA-256. No direct MAST retrieval was performed. The reference d ephemeris (P = 11.381940 d, midpoint BJD 2458469.33823, duration 2.117 h) and b/c companion windows are recorded in the protocol; distinguish these saved archive values from the post-hoc measured event-time fit.
- Fixed-ephemeris joint depth is 2,541 ± 69 ppm formal. Sector values, point/event coverage, gap flag, FITS column and `CROWDSAP`/`FLFRCSAP` are tabulated in [`data/research/toi270d/README.md`](../data/research/toi270d/README.md). Values are based on `PDCSAP_FLUX`; the dilution/aperture header factors were recorded but not independently corrected or varied, and the effect of alternative flux corrections was not tested.
- With known b/c windows excluded, the broad 0.5–20 d BLS recovery has a maximum at 11.37964 d. Keeping those windows instead gives the c-period peak at 5.66043 d. These are known-system diagnostics, not a blind discovery, FAP or independent validation.
- A six-event timing fit gives 11.37999 d formal, but was motivated post hoc by the fixed-depth/BLS discrepancy. It includes a warning in S04 that one short segment's d mask was ignored during detrending. The timing result is exploratory; correlated noise and search-selection uncertainty are not included.
- Both JSON results record analysis source commit `a74d2424b16542f72d3a899bb5d5b8d081305592`; the event-time result does not replace the registered fixed ephemeris. `make toi270d` was rerun after the timing script was added and regenerated both JSONs.

### 10. Alternative target screening: TOI-3505.01

A source repository at Git commit `8df16e2f7cd3f5acb5c1db9c86e2133f6fa1ec83` was inspected as a possible next target. It has a substantial public analysis record: four TESS sectors (14, 41, 54, 81), a 27-event/5.05-year timing baseline, SPOC validation products, neighbor screens, and stated limits including an unresolved 0.517-arcsecond companion. The repository includes sector CSV curves and derived pixel/validation summaries, but its tracked tree has no underlying light-curve or target-pixel FITS products. The CSVs are normalized/cleaned derived data, not substitutes for the source FITS; a fresh MAST download is unavailable through this runtime. Thus TOI-3505.01 is a promising, well-documented candidate-level follow-up target, but no independent reanalysis was run and no primary-data reproducibility was established. Before adopting it, acquire/hash the four original light-curve products and suitable TPFs through an allowed archive path, verify pipeline versions, and independently reproduce at least the event-level and pixel-level checks. It remains a candidate, not a confirmed planet or a new project discovery.

## Data and image handling for GitHub

Raw FITS observations are excluded via `.gitignore` because the datasets are multi-megabyte and are already available from upstream sources. Reproducible fetch scripts, English documentation, source inventory, and SHA-256 checksums are tracked instead. Compact derived JSON outputs and generated PNG figures are included. See [`data/SOURCES.md`](../data/SOURCES.md). Recreate the full pinned environment/results using `make setup` followed by `make reproduce`. The target downloads all public demo/research inputs, verifies the checksums, runs tests and all analysis scripts, and regenerates the figures.

Data origins:

- M13 demonstration images: [`astropy/astropy-data`](https://github.com/astropy/astropy-data), FITS image tutorial data.
- TESS WASP-126 b positive control: [`astropy/astropy-data`](https://github.com/astropy/astropy-data), `timeseries` sample.
- TIC 4206066 S06/S32/S98 light curves: [`xaviercallens/TIC4206066-Exoplanet-Verification`](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification), a public mirror. This is not a direct MAST provenance check.

## Software and verification

- Python 3.10+; the reproducible CI environment is pinned for Python 3.11 in `requirements-lock.txt` and includes NumPy, SciPy, Astropy, Wotan, TLS, Matplotlib, and pytest.
- The v2 robustness implementation and tests are versioned at `f6fd3a3dc245e11c1b098193df215bcb699fa7a8`; the TIC 4206066 robustness JSON was generated at `922419496deb81188927d1880107c9230e376a34` with this unchanged module. The latest `make test check` run completed **38 passed** plus compileall and `git diff --check`. The full `make toi270d` run also completed after adding the exploratory event-timing analysis; both TOI-270 d JSON outputs were regenerated from source commit `a74d2424b16542f72d3a899bb5d5b8d081305592`.
- The revised preregistered null design was committed at `dc966a3055200efc7be6d5b60e3fda6b63cb4eb2`: ≥200 matched same-camera/CCD controls plus ≥10,000 raw-control block-bootstrap resamples, each rerunning the full pipeline. This is a design only, not an executed result; the 10,000 resamples do not create 10,000 independent controls.
- GitHub Actions is configured for pull requests and pushes to `main`; `.github/pull_request_template.md` requests an independent human review.
- Figure generation uses Matplotlib; it does not modify the scientific result JSON beyond the explicitly generated outputs.

## Scientific naming and discovery credit

The TIC 4206066 target is a star and its signals are exoplanet-candidate claims; the Minor Planet Center's small-body designation process is not automatically relevant. An object cannot responsibly be named on the basis of this exploratory analysis. Establishing a discovery and credit requires independent validation, priority checks, and acceptance through the relevant scientific bodies.

## References

- [Astropy FITS image tutorial](https://learn.astropy.org/tutorials/FITS-images.html)
- [MAST TESS light-curve tutorial](https://spacetelescope.github.io/mast_notebooks/notebooks/TESS/beginner_how_to_use_lc/beginner_how_to_use_lc.html)
- [TIC 4206066 candidate report, Zenodo 10.5281/zenodo.22967456](https://doi.org/10.5281/zenodo.22967456)
- [TIC 4206066 data/code deposit, Zenodo 10.5281/zenodo.22967099](https://doi.org/10.5281/zenodo.22967099)
- [TIC 4206066 Sector 110 pre-registration, Zenodo 10.5281/zenodo.23175179](https://doi.org/10.5281/zenodo.23175179)
- [Gaia DR4 release scenario](https://www.cosmos.esa.int/web/gaia/release-scenario) (general release information; no target query was performed here)
- [MPC minor-planet designations](https://docs.minorplanetcenter.net/mpc-ops-docs/designations/how-asteroids-are-named/)
