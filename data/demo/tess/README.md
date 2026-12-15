# TESS transit-search positive control

This is a real TESS Sector 1 light curve for TIC 25155310, also known as WASP-126. A MAST tutorial identifies WASP-126 as a known planet host and gives a WASP-126 b orbital period of 3.288776 days: [TESS light-curve tutorial](https://spacetelescope.github.io/mast_notebooks/notebooks/TESS/beginner_how_to_use_lc/beginner_how_to_use_lc.html). The FITS light-curve product is mirrored in the public Astropy data repository and can be fetched with [`scripts/download_tess_demo.sh`](../../../scripts/download_tess_demo.sh).

## Skytrack result

The `skytrack transit` BLS command used 18,103 cadences with zero quality flags over 27.879 days. Searching periods from 0.5 to 10 days recovered:

- Period: **3.288853 days** (about 6.6 seconds from the cited 3.288776-day value)
- Transit epoch: **1327.520649 BTJD** (the FITS time scale is TDB)
- Duration: **0.12 days**
- Depth: **6,679 ppm**
- Depth / fitted uncertainty: **128.4**

This is a successful recovery of a **known planet**, not a new discovery. It is a positive control for the BLS implementation on an actual TESS light curve. A transit-like signal still needs validation against known-object catalogs, eclipsing binaries, instrumental artifacts, and independent observations before it can be called a planet.

Reproduce it with:

```bash
./scripts/download_tess_demo.sh
.venv/bin/skytrack transit \
  data/demo/tess/hlsp_tess-data-alerts_tess_phot_00025155310-s01_tess_v1_lc.fits \
  --min-period 0.5 --max-period 10 \
  --output data/demo/tess/wasp126-b-result.json
```
