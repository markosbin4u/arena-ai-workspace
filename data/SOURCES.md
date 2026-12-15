# Data sources, retrieval, and integrity

The repository stores analysis code, small result JSON files, documentation, and derived figures. Raw FITS observations remain excluded by `.gitignore` (about 18.5 MB in the current local sample) and are downloaded on demand from their public source repositories. The assets below are not generated or simulated; refer to the original providers and cite them when reusing the data.

## Source inventory

| Dataset | Local destination | Source and retrieval | Use in this project |
|---|---|---|---|
| Five M13 blue exposures | `data/demo/m13/*.fits` | Astropy FITS tutorial data in [`astropy/astropy-data`](https://github.com/astropy/astropy-data), `tutorials/FITS-images`; `scripts/download_m13_demo.sh` | Image-sequence software smoke test only; baseline is about 47 seconds. |
| TIC 25155310 / WASP-126 Sector 1 light curve | `data/demo/tess/*.fits` | Public sample in [`astropy/astropy-data`](https://github.com/astropy/astropy-data), `timeseries`; `scripts/download_tess_demo.sh` | Positive control for a known exoplanet (WASP-126 b), not a new discovery. |
| TIC 4206066 S06/S32/S98 light curves | `data/research/tic4206066/*.fits` | Public mirror [`xaviercallens/TIC4206066-Exoplanet-Verification`](https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification), `data/mast`; `scripts/download_tic4206066_data.sh` | Targeted re-analysis of previously reported candidates. These FITS files were not checked against a fresh direct MAST download in this workspace. |

The scripts clone the upstream GitHub repositories and copy only the named files. Re-run the integrity check after download:

```bash
sha256sum -c data/SHA256SUMS
```

## SHA-256 checksums of the local analysis inputs

Checksums were generated from the exact local FITS files used for the recorded runs. They make source updates or accidental file changes detectable; a mismatch requires investigation, not a blind checksum update.
