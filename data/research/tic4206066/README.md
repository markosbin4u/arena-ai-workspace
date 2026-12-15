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
