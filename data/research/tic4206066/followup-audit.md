# Follow-up audit: Gaia DR3, secondary signal, and Sector 110 status

Date checked: 2026-12-15 (UTC). This supplements the targeted re-analysis in `README.md`; it does not validate a planet.

## Gaia DR3 and unresolved companions

I inspected the Gaia DR3 cone-search table distributed with the public TIC 4206066 verification repository (target source `Gaia DR3 3220388198192519424`; table radius 240 arcsec). This is an existing DR3 table, not a fresh Gaia DR4 query and not a direct query to ESA's archive.

- Target: G = 10.513, parallax = 28.0750 ± 0.0176 mas, RUWE = 1.214, astrometric excess-noise significance = 15.76. The parallax corresponds to about 35.6 pc / 116 light-years by simple inversion; this is the star's distance, not a measured distance to any transiting body.
- The companion tables inspected for Gaia DR3 non-single-star acceleration and two-body solutions have headers but no target rows. That is not proof that there is no companion; unresolved or unmodelled companions remain possible. In particular, elevated astrometric excess-noise significance is a caution flag, not a companion detection.
- The cone table has a Gaia source 11.06 arcsec away (G = 18.746). A rough G-band flux-ratio estimate says that a *total* eclipse of that source could cause at most about 509 ppm of dilution in the combined G-band light, close to the 437 ppm depth in our simple combined search. The estimate is only a screening calculation: Gaia G is not the TESS response, aperture throughput is not included, and it does not show that the neighbour is eclipsing. It does mean blending cannot be dismissed from this calculation alone. The next brighter nearby entries are 14.15 arcsec (G = 19.810; ~191 ppm maximum in the same rough estimate) and 21.08 arcsec (G = 20.933; ~68 ppm).
- Gaia DR4 has not been checked for this target in this workspace. The available local table is DR3 only. A direct DR4 cross-match remains open.

## Secondary published signal and our limited BLS cross-check

The public verification repository's later audit documents a second *published, unconfirmed* transit-like signal, “B”, with ephemeris P = 11.13274538 days and BTJD epoch 4000.86587; its quoted model depth is about 1,092 ppm. This is separate from signal A near 3.182785 days. The same audit explicitly leaves substantial false-positive uncertainty for B (including unresolved-companion and signal-link concerns); neither signal is a confirmed planet.

Our initial broad, simplified BLS run over the three local sector products found a strongest peak near 11.161 days, not the published B ephemeris. Narrowing the search around 11.10–11.17 days still returned about 11.1615 days. Per-sector peaks were inconsistent (S32 near 11.28 days; S98 at the 11.30-day search boundary; S06's ~22-day baseline is too short for a reliable 11-day period search). Those first runs did **not** reproduce signal B. Their outputs remain as diagnostic results: `secondary-signal-result.json` and `secondary-narrow-result.json`.

After the third-party audit highlighted a different detrending treatment, we ran a broader, explicitly post-hoc sensitivity analysis: running-median windows of 0.5, 0.75, 1.0, 1.5, and 2.0 days, each with QLP DET_FLUX and SAP_FLUX; SPOC PDCSAP_FLUX was used for S06/S32 in all cases; all curves were binned to 10 minutes. The period search was still restricted to the literature-informed 10.9–11.3-day window. Across all ten configurations, the strongest local periods ranged only from **11.132725 to 11.132784 days**, close to the published 11.132745-day period. Depths ranged from **807 to 994 ppm**, durations from **0.0385 to 0.049 days** (about 55–71 minutes), and nominal depth SNRs from **10.5 to 14.7**. Thus the period is stable under these particular processing choices, while the depth/duration and nominal SNR remain method-dependent. The paper's fitted duration is longer (~1.66 h), another unresolved difference.

In the 1-day DET_FLUX configuration, a simple box depth at the published B ephemeris was present in all three sector products: S06 **896 ± 125 ppm** (2/2 predicted windows covered, only 3 binned in-transit points), S32 **815 ± 109 ppm** (2/3 windows, 12 points), and S98 **863 ± 116 ppm** (3/5 windows, 20 points). Using S98 SAP_FLUX instead gave **824 ± 310 ppm**. This is cross-sector consistency at a fixed, published ephemeris, but the Sector 6 sampling is especially sparse and the statistic is not a full per-event fit.

Across all configurations, the fixed-ephemeris depth was about **777–986 ppm**, while quarter-phase-offset control depths were roughly **−60 to +168 ppm**. Mirrored-flux BLS peaks had power 18–55, versus 55–108 at the candidate dips. These are useful diagnostics, but not a calibrated null distribution: some offset controls are nonzero, we searched a narrow period range after seeing the published signal, the detrending does not mask predicted transits, and no multiple-trials or red-noise correction was applied. This is **not** an independent blind discovery, the preregistered S110 test, or planet validation. Full control outputs: `scripts/explore_tic4206066_secondary.py` and `secondary-detrended-result.json`; the plotted 1-day DET_FLUX case is `docs/assets/tic4206066-signal-b-exploratory.png`.

A separate, non-peer-reviewed third-party audit page, checked on 2026-12-15, describes its own reduction of the same public archive products. It reports A at 423 ± 30 ppm using 20 well-covered transits, B at 1,025 ppm using six transits, and a blind BLS peak at 11.1327 days (its highest peak, Δχ² = 238.2). It also reports a mirrored-flux noise ceiling Δχ² = 72.3. The external page says its analysis is its own reduction—not the candidate author's pipeline—and explicitly states it is not validation. We have not independently reproduced that page's detrending, uncertainty model, event selection, or null tests, so these remain **reported third-party results, not our measurements**. Our new narrow-window sensitivity run now recovers a nearby period under a different simple flattening, but does not reproduce the full third-party analysis or its statistical calibration. Source: <https://www.heresylab.space/tic-4206066>; its linked products include `lightcurve.json` and `periodogram.json`.

## Sector 110: what is and is not established

The upstream verification repository contains a fail-closed fetcher that queries MAST and a pre-registration reference (Zenodo DOI `10.5281/zenodo.23175179`). Its checked GitHub tree contains prediction and dry-run/self-test files, but no Sector 110 light-curve product or evaluated outcome. The latest repository commit visible to this audit is dated 2026-10-11, and its scheduler receipt is explicitly a dry run with status `AWAITING_SECTOR_110_DATA`; the “passed” cases are synthetic controls, not observations. The fetch script explicitly refuses evaluation with its convenience runner because those thresholds are not the registered analysis.

I could not query or download MAST directly in this workspace. A separate public audit page checked on 2026-12-15 states that Sector 110 has closed but the data are still not public on MAST, with no release date promised. This is a **secondary web report**, not an MAST query or an official archive response. Therefore we still have no verified MAST availability status. No S110 FITS were downloaded, opened, or scored here. The next valid step remains a live MAST product query, followed—if the registered product is available—by hashing and running the exact frozen pre-registered code in its pinned environment before inspecting alternate pipelines. This avoids substituting our simplified BLS for the registered test.

## Interpretation and next actions

1. Keep A and B labelled as unconfirmed transit-like signals; do not claim a planet or a new discovery.
2. Query current Gaia DR4 for the target and neighbours, but separately pursue high-resolution imaging / pixel-level localization because catalogue astrometry alone cannot exclude a close unresolved companion.
3. Check MAST directly for the registered SPOC Sector 110 product and follow the pre-registration exactly. Treat the old GitHub dry-run receipt only as historical context.
4. For B, the initial ~11.16-day peak is not a recovery; the later ~11.1327-day peak is a targeted sensitivity result, not a blind detection. Reproduce the candidate author's event-level analysis and calibrated uncertainty/null tests before making a significance claim.

## Provenance

- Gaia DR3 table and audit artifacts: <https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification> (queried via GitHub API on 2026-12-15; this is not MAST or a Gaia DR4 query).
- Upstream registered-test reference: <https://doi.org/10.5281/zenodo.23175179>.
- Non-peer-reviewed third-party audit page, including its own archive reduction and S110 availability statement: <https://www.heresylab.space/tic-4206066> (checked 2026-12-15; not MAST and not the candidate author's preregistered outcome).
