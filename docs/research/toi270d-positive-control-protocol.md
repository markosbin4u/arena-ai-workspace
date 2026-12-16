# Preregistered analysis protocol: TOI-270 d positive control

**Status:** the pinned-input independent recovery was run after this protocol was committed. The fixed-ephemeris depth differed from the broad-search maximum, so a separate timing-refinement addendum will be committed before any event-time fitting. This remains a reproducibility benchmark for a **previously confirmed** planet, not a new detection or independent validation.

## Why this target

TOI-270 d is a confirmed transiting planet in a compact three-planet system. Compared with the sparse TIC 4206066 B case, this benchmark offers three consecutive TESS sectors (S03–S05), an archive ephemeris, multiple predicted events, and explicitly saved inner-planet ephemerides. It is useful for testing whether Skytrack's data handling and transit measurements recover a known signal. A successful benchmark validates only software behavior on these inputs; it is not evidence of a new planet.

## Data and provenance

- Use only the three unmodified MAST/SPOC light-curve FITS files mirrored in `Biswajit1999/toi-270d-exoplanet-report` at source commit `59c1e3c25270c696d6f106d2e6c29989cd3d91f2`.
- S03 `tess2018263035959-s0003-0000000259377017-0123-s_lc.fits`, SHA-256 `edaa0de029f6fde3d045352887ef1a2950bb9b38fc18075066c81d7638feb695`.
- S04 `tess2018292075959-s0004-0000000259377017-0124-s_lc.fits`, SHA-256 `09f1e69d89dce001e447fbc509b9453f033b2428d183add334b43b93dbc8c93b`.
- S05 `tess2018319095959-s0005-0000000259377017-0125-s_lc.fits`, SHA-256 `739250df0d1ccda4304e01213f1f0f53c24603e3e223ff646157b6721665a9d5`.
- Source notes identify these as MAST TESS SPOC products, TIC 259377017. The hashes prove identity with the pinned GitHub mirror files, not a fresh archive retrieval in this runtime.
- Saved NASA Exoplanet Archive `pscomppars` values: d P = 11.381940 d, midpoint = 2458469.33823 BJD, duration = 2.117 h. Convert epoch to BTJD by subtracting 2,457,000.
- Saved companion ephemerides: b P = 3.35992 d, midpoint = 2458461.01464 BJD, duration = 1.294 h; c P = 5.66051 d, midpoint = 2458463.08056 BJD, duration = 1.682 h. Convert both epochs to BTJD using the same offset.

## Planned checks

1. Verify FITS headers/columns, quality flags, per-sector time ranges, cadence, and hashes. Load finite `TIME`, `PDCSAP_FLUX`, `PDCSAP_FLUX_ERR` with `QUALITY == 0`; normalize each sector independently and preserve boundaries.
2. At d's fixed archive ephemeris, detrend each sector with a 1-day biweight, masking the predicted b, c, and d windows only during trend estimation. Report per-sector depth/error, predicted/observed transit counts, event-by-event coverage and gaps, plus a joint depth. Label all BLS errors formal and conditional.
3. For a recovery diagnostic, detrend again masking the known b and c windows but **not** d, then search 0.5–20 d with 10 logarithmically spaced durations from 0.04 to 0.15 d and a geometric period grid satisfying `delta(log P) <= dmin/(4*T)`, where T is the measured full time span and dmin = 0.04 d. Record exact period count, maximum period/power/SDE/depth, and whether the maximum is near the saved d ephemeris. Masking b/c is prespecified because the c harmonic near twice 5.6605 d can contaminate an 11.38 d search. This targeted system-level search is a known-planet recovery check, not a blind discovery or calibrated FAP.
4. Compare a companion-unmasked search as a diagnostic only to show the impact of the c harmonic; do not select a result after seeing which is more favorable.
5. Report sector-depth agreement, data gaps, any discrepancies with the saved archive ephemeris, and limitations from stellar/instrumental variability, dilution, PDCSAP processing, and formal white-noise errors. Do not infer new discovery credit.

## Stop rules

- If hashes or required columns fail, stop and document rather than silently substituting data.
- If masks/gap handling or the grid cannot meet the declared rule, report the actual configuration and do not claim the planned test was completed.
- Do not calculate a candidate FAP from this positive-control search. No TPF localization or new photometry is part of this protocol.

## Prospective timing-refinement addendum (registered before event-time fits)

The first positive-control run found a fixed-archive-ephemeris depth near 2,541 ppm, while the broad companion-masked BLS maximum was near 11.37964 d. To test whether accumulated timing drift explains the lower fixed-epoch depth, before fitting event times:

- Keep the reported 11.38194 d period and its predicted transit centers to assign integer event numbers; do not use the BLS peak to choose which events to fit.
- Per predicted d event in S03–S05, fit a box depth and midpoint on a fixed grid of ±0.10 d around the archive-predicted center at 0.0005 d steps, with duration fixed at 2.117 h. Use only quality-zero data within ±0.35 d of the predicted event; exclude b/c windows and other d windows from the local out-of-transit baseline. Require at least 4 in-event points and 20 baseline points; otherwise flag the event as unavailable.
- Choose the midpoint that maximizes the positive-depth weighted improvement over a constant local baseline. Report every fitted event and its local baseline/error; do not use the grid maximum as a significance test.
- Fit a weighted linear ephemeris to the retained fitted event times against their preassigned cycle numbers. Report residuals and the difference from the archive period; do not update the archive ephemeris or claim an independent timing result from this short baseline.
- Keep this timing fit exploratory. The local epoch search creates selection freedom, the fixed box ignores ingress/egress and red noise, and the points were used to discover the BLS peak. No FAP or new-discovery statement is permitted.
