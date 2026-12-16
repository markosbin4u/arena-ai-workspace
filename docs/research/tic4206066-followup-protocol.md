# Preregistered follow-up protocol: TIC 4206066 robustness review

**Status:** prospective protocol; the broad search, control-star ensemble, new injections, and null comparison below have **not** been run. This revision supersedes the earlier null-design paragraph; it is recorded before any such execution. No results are implied. Any change after seeing new periodogram/null results must be separately dated and justified.

## Scope and provenance gates

- Target: TIC 4206066. This remains a study of previously reported transit-like signals; no planet claim is made.
- Existing input files are S06/S32 SPOC (`PDCSAP_FLUX`) and S98 QLP (`DET_FLUX`, subject to FITS-column/header verification). Their pipelines differ. Verify their recorded hashes against `data/SHA256SUMS`; this establishes identity with the repository's mirror files, not independent MAST provenance.
- Before calling any sector an independent replication, inspect the cited publication/pre-registration and record which sectors/data products its authors actually used. Sector 110 is not present locally and must not be treated as tested.
- The published B ephemeris used for fixed-ephemeris diagnostics is P = 11.132745380039134 d, T0 = 4000.8658739613074 BTJD, duration = 0.045 d. Keep this distinct from post-hoc BLS-fit ephemerides; label any plot with the exact fitted P/T0 and fitting data.

## Primary search and statistic

- Search the merged available target light curves over the preregistered operational range **0.5–20 d**, with **10 logarithmically spaced durations from 0.035 to 0.080 d (inclusive)**. This is the full range for this follow-up, not a survey-wide search.
- Apply the same fixed quality cuts, product-specific normalization, and detrending to target and controls. Do not mask unknown candidate transit windows during detrending. Preserve per-sector segment boundaries.
- Statistic: maximum BLS signal-detection efficiency (SDE) over the entire fixed period-duration grid. Also report the corresponding maximum power and fitted parameters as descriptive values; neither is a planet validation statistic.
- Require at least two observed transit events and at least three in-transit cadences in total. Report these counts and identify events that touch a data gap or sector boundary.
- Set grid density from the full time span T and shortest trial duration dmin = 0.035 d, with adjacent logarithmic periods satisfying `delta(log P) <= dmin/(4*T)`. For T = 2577.55 d this is approximately **1,086,663 periods** over 0.5–20 d (recompute from the actual time span and record the exact count before analysis). Use identical periods/durations for target and controls; do not center a recovery grid on the injected period.

## Null/control ensemble

- Do not interpret the existing post-detrending circular-shift experiment as an inferential p-value: it shifts already processed flux, uses a post-hoc narrow window, and does not rerun the full pipeline.
- Primary empirical comparison: process a preregistered set of **at least 200 control stars** from the same TESS camera/CCD and sectors, with Tmag within ±1 of the target where available. Select controls using catalog metadata and data availability only, before inspecting their periodograms; do not exclude stars based on their periodograms. Each control is a raw-input pseudo-null and must pass through the complete same quality handling, normalization, detrending, and full-range search pipeline. Publish TIC IDs, input-product hashes, exclusions, and every control maximum. The empirical tail resolution is limited by the number of distinct controls; do not extrapolate a smaller p-value than the ensemble supports.
- In addition, run **at least 10,000 preregistered block-bootstrap null realizations** using the same selected controls' raw, quality-filtered flux (before normalization/detrending). Preserve sector boundaries, the observed target timestamps/gaps, the observed error values, and per-sector blocks. For each draw, resample contiguous raw-flux blocks from the matched control pool with replacement into each target sector's cadence, then rerun the complete quality/normalization/detrending and 0.5–20 d search. Fix block lengths before looking at any resulting BLS/SDE: use 5, 20, and 60 cadences as three separately reported strata (use contiguous segments only; do not bridge gaps). Keep each draw's random seed and source control IDs. No target transit windows may be masked, and no search-range restriction or period-grid centering may be introduced after results are seen.
- The predeclared statistic is the maximum BLS SDE over the entire period-duration grid, with maximum power, period, duration, event count, and depth reported as diagnostics. Compare target statistic to both (a) the finite empirical control distribution and (b) each of the three block-bootstrap distributions; report exceedance counts and plus-one empirical tail fractions only as conditional diagnostics. The 10,000 resamples do **not** create 10,000 independent stars or improve the effective tail resolution beyond the distinct controls; state that limitation and do not present a bootstrap tail fraction as a calibrated candidate FAP. If adequate matched raw products or a trustworthy complete-pipeline implementation are unavailable, do not run or substitute another null; report calibration as not performed.

## Injection/recovery

- Separate two estimands and label them: (A) mask-aware sensitivity, if masking is part of the declared production pipeline; (B) end-to-end unmasked sensitivity, where the injection window is not supplied to detrending. The unmasked arm is primary for blind-search sensitivity.
- Use both trapezoidal injections with finite ingress/egress and box injections; record depth, duration, period, random epoch, and seed for every trial. Master RNG seed: **20261216**. Apply the same declared detrending and broad-search settings to paired baseline/injected curves; distinguish the computationally tractable local-sensitivity mode from full-range blind-search recovery, and do not describe the former as blind completeness.
- Randomize the phase of the period grid independently of each injected period so the true period is not guaranteed to lie exactly on a grid point. The recovery rule (period/epoch tolerance, minimum SNR/SDE, depth-recovery range, and minimum observed events) must be fixed before running and reported with every result.
- Target at least **50 trials per reported period/depth/shape cell**, with periods/depths/durations chosen before the runs; report Wilson intervals and the actual number of completed trials. If the full search is computationally infeasible, report only the local sensitivity study and explicitly leave blind-search completeness unmeasured. The existing three phases per cell are not adequate for general completeness claims.

## Additional available-column diagnostic (not TPF vetting)

- The local SPOC products contain `PSF_CENTR1/2`, `MOM_CENTR1/2`, and `POS_CORR1/2`; the QLP product contains `SAP_X/Y` and `SAP_BKG`. For the fixed published B ephemeris only, report per-event in-transit minus local out-of-transit medians for these columns. Use same-sector out-of-event samples within ±0.5 d, excluding reported A and B windows expanded by one duration on either side; require at least two in-event and five local comparison cadences, otherwise mark the event unmeasurable. Do not fit/refine the ephemeris on these columns. This is a low-power diagnostic for association with measured position/background changes, not centroid localization or a substitute for TPF difference imaging.
- State the number of usable events and points. Given sparse sampling and known sector systematics, do not interpret a null centroid difference as proof of on-target origin, or a nonzero difference as source localization without pixel-level data.

## Required data diagnostics and reporting

- Verify the actual FITS column names and product metadata. Report SPOC `CROWDSAP` and `FLFRCSAP` from the relevant headers, and clearly distinguish these from the QLP product's own corrected flux and aperture conventions.
- For the fixed published B ephemeris, provide per-sector depths with uncertainties, number of observed events/cadences, and whether any event overlaps a gap or sector edge. Inflate or otherwise validate errors against red-noise/event-level scatter; do not use formal white-noise errors alone as inferential uncertainties.
- Record raw-file SHA-256 hashes, source/release identifiers, code commit, package versions, random seeds, exact period grid/count, and all analysis commands.
- Report missing TPF/centroid/difference-image vetting and missing Sector 110 data explicitly. No candidate may be described as a confirmed planet.
