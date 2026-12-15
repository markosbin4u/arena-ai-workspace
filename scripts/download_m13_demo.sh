#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/data/demo/m13"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$DEST"

git clone --quiet --depth 1 --filter=blob:none --sparse --branch gh-pages \
  https://github.com/astropy/astropy-data.git "$TMP/astropy-data"
git -C "$TMP/astropy-data" sparse-checkout set tutorials/FITS-images

for n in 0001 0002 0003 0004 0005; do
  cp "$TMP/astropy-data/tutorials/FITS-images/M13_blue_${n}.fits" "$DEST/"
done
printf 'Downloaded five M13 FITS exposures to %s\n' "$DEST"
printf 'The files are intentionally excluded from Git; see observations.csv and README.md.\n'
