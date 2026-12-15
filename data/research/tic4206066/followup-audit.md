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

Our own broad, simplified BLS run over the three local sector products found a strongest peak near 11.161 days, not the published B ephemeris. Narrowing the search around 11.10–11.17 days still returned about 11.1615 days. Per-sector peaks were inconsistent (S32 near 11.28 days; S98 at the 11.30-day search boundary; S06's ~22-day baseline is too short for a reliable 11-day period search). Therefore **this implementation did not independently reproduce signal B**. The output JSONs are retained as negative/diagnostic results: `secondary-signal-result.json` and `secondary-narrow-result.json`. These were exploratory searches, not a calibrated significance or a test of the pre-registration.

## Sector 110: what is and is not established

The upstream verification repository contains a fail-closed fetcher that queries MAST and a pre-registration reference (Zenodo DOI `10.5281/zenodo.23175179`). Its GitHub tree contains prediction and dry-run/self-test files, but no Sector 110 light-curve product or evaluated outcome. The latest repository commit visible to this audit is dated 2026-10-11, and its scheduler receipt is explicitly a dry run with status `AWAITING_SECTOR_110_DATA`; the “passed” cases are synthetic controls, not observations. The fetch script explicitly refuses evaluation with its convenience runner because those thresholds are not the registered analysis.

I could not query or download MAST in this workspace, so I **cannot conclude whether Sector 110 data are now publicly available**. No S110 FITS were downloaded, opened, or scored here. A valid next step is a live MAST product query, followed—if the registered product is available—by hashing and running the exact frozen pre-registered code in its pinned environment before inspecting alternate pipelines. This avoids substituting our simplified BLS for the registered test.

## Interpretation and next actions

1. Keep A and B labelled as unconfirmed transit-like signals; do not claim a planet or a new discovery.
2. Query current Gaia DR4 for the target and neighbours, but separately pursue high-resolution imaging / pixel-level localization because catalogue astrometry alone cannot exclude a close unresolved companion.
3. Check MAST directly for the registered SPOC Sector 110 product and follow the pre-registration exactly. Treat the old GitHub dry-run receipt only as historical context.
4. For B, do not use our ~11.16-day peak as a recovery. Reproduce the authors' event-level analysis and uncertainty/null tests if the inputs and pinned analysis environment are available.

## Provenance

- Gaia DR3 table and audit artifacts: <https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification> (queried via GitHub API on 2026-12-15; this is not MAST or a Gaia DR4 query).
- Upstream registered-test reference: <https://doi.org/10.5281/zenodo.23175179>.
