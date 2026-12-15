#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/data/demo/tess"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$DEST"
git clone --quiet --depth 1 --filter=blob:none --sparse --branch gh-pages \
  https://github.com/astropy/astropy-data.git "$TMP/astropy-data"
git -C "$TMP/astropy-data" sparse-checkout set timeseries
cp "$TMP/astropy-data/timeseries/hlsp_tess-data-alerts_tess_phot_00025155310-s01_tess_v1_lc.fits" "$DEST/"
printf 'Downloaded the TESS Sector 1 light curve to %s\n' "$DEST"
