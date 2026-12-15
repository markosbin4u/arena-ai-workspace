#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/data/research/tic4206066"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$DEST"
git clone --quiet --depth 1 --filter=blob:none --sparse \
  https://github.com/xaviercallens/TIC4206066-Exoplanet-Verification.git "$TMP/source"
git -C "$TMP/source" sparse-checkout set data/mast
cp "$TMP/source"/data/mast/*.fits "$DEST/"
printf 'Downloaded the three published TESS FITS products for TIC 4206066 to %s\n' "$DEST"
printf 'Source mirror: github.com/xaviercallens/TIC4206066-Exoplanet-Verification (data/mast).\n'
printf 'These data contain an already reported candidate; this is independent replication, not a new discovery.\n'
