# Preregistered follow-up protocol: TIC 4206066 robustness review

**Status:** protocol only; no analyses described below have been run. Record the commit containing this file before accessing outputs from the follow-up. Any subsequent change to the protocol must be dated and justified before execution.

## Scope and provenance gates

- Target: TIC 4206066. This remains a study of previously reported transit-like signals; no planet claim is made.
- Existing input files are S06/S32 SPOC (`PDCSAP_FLUX`) and S98 QLP (`DET_FLUX`, subject to FITS-column/header verification). Their pipelines differ. Verify their recorded hashes against `data/SHA256SUMS`; this establishes identity with the repository's mirror files, not independent MAST provenance.
- Before calling any sector an independent replication, inspect the cited publication/pre-registration and record which sectors/data products its authors actually used. Sector 110 is not present locally and must not be treated as tested.
- The published B ephemeris used for fixed-ephemeris diagnostics is P = 11.132745380039134 d, T0 = 4000.8658739613074 BTJD, duration = 0.045 d. Keep this distinct from post-hoc BLS-fit ephemerides; label any plot with the exact fitted P/T0 and fitting data.

## Primary search and statistic

- Search the merged available target light curves over the preregistered operational range **0.5–20 d**, with durations **0.035–0.080 d**. This is the full range for this follow-up, not a survey-wide search.
- Apply the same fixed quality cuts, product-specific normalization, and detrending to target and controls. Do not mask unknown candidate transit windows during detrending. Preserve per-sector segment boundaries.
- Statistic: maximum BLS signal-detection efficiency (SDE) over the entire fixed period-duration grid. Also report the corresponding maximum power and fitted parameters as descriptive values; neither is a planet validation statistic.
- Require at least two observed transit events and at least three in-transit cadences in total. Report these counts and identify events that touch a data gap or sector boundary.
- Set grid density from the full time span T and shortest trial duration dmin = 0.035 d, with adjacent logarithmic periods satisfying `delta(log P) <= dmin/(4*T)`. For T = 2577.55 d this is approximately **1,086,663 periods** over 0.5–20 d (recompute from the actual time span and record the exact count before analysis). Use identical periods/durations for target and controls; do not center a recovery grid on the injected period.

## Null/control ensemble

- Do not interpret the existing post-detrending circular-shift experiment as an inferential p-value: it shifts already processed flux, uses a post-hoc narrow window, and does not rerun the full pipeline.
- Primary empirical comparison: process a preregistered set of **at least 100 control stars** from the same TESS camera/CCD and sectors, with Tmag within ±1 of the target where available. Select controls using catalog metadata and data availability only, before inspecting their periodograms. Use the same pipeline, fixed search grid, quality cuts, and maximum-SDE statistic. Publish the TIC IDs, input-product hashes, exclusions, and all control maxima. The empirical tail resolution is limited by the number of controls; do not extrapolate a smaller p-value than the ensemble supports.
- If suitable control light curves cannot be obtained or their provenance/processing cannot be matched, report that the false-alarm calibration was not performed. Do not substitute an unvalidated circular shift and call it a calibrated FAP.
- A target-only resampling null may be added as a separately labelled sensitivity analysis only after specifying a cadence-preserving block method and validating that its blocks preserve the relevant red noise and time-dependent systematics. Each realization must begin from raw input flux and rerun quality handling, normalization, detrending, and the complete search. It is not the primary significance estimate.

## Injection/recovery

- Separate two estimands and label them: (A) mask-aware sensitivity, if masking is part of the declared production pipeline; (B) end-to-end unmasked sensitivity, where the injection window is not supplied to detrending. The unmasked arm is primary for blind-search sensitivity.
- Use both trapezoidal injections with finite ingress/egress and box injections; specify the depth, duration, period, random epoch, and seed for every trial. Apply the identical detrending and the full 0.5–20 d search to baseline and injected data.
- Randomize the phase of the period grid independently of each injected period so the true period is not guaranteed to lie exactly on a grid point. The recovery rule (period/epoch tolerance, minimum SNR/SDE, depth-recovery range, and minimum observed events) must be fixed before running and reported with every result.
- Use enough trials per cell to make uncertainty useful; report binomial intervals. The existing three phases per cell are not adequate for general completeness claims.

## Required data diagnostics and reporting

- Verify the actual FITS column names and product metadata. Report SPOC `CROWDSAP` and `FLFRCSAP` from the relevant headers, and clearly distinguish these from the QLP product's own corrected flux and aperture conventions.
- For the fixed published B ephemeris, provide per-sector depths with uncertainties, number of observed events/cadences, and whether any event overlaps a gap or sector edge. Inflate or otherwise validate errors against red-noise/event-level scatter; do not use formal white-noise errors alone as inferential uncertainties.
- Record raw-file SHA-256 hashes, source/release identifiers, code commit, package versions, random seeds, exact period grid/count, and all analysis commands.
- Report missing TPF/centroid/difference-image vetting and missing Sector 110 data explicitly. No candidate may be described as a confirmed planet.
