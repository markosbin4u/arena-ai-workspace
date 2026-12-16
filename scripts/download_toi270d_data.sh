#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/data/research/toi270d"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
REPO="https://github.com/Biswajit1999/toi-270d-exoplanet-report.git"
SOURCE_COMMIT="59c1e3c25270c696d6f106d2e6c29989cd3d91f2"
git clone --quiet --filter=blob:none --no-checkout "$REPO" "$TMP/source"
git -C "$TMP/source" fetch --quiet --depth=1 origin "$SOURCE_COMMIT"
git -C "$TMP/source" checkout --quiet "$SOURCE_COMMIT"
mkdir -p "$DEST"
for file in \
  tess2018263035959-s0003-0000000259377017-0123-s_lc.fits \
  tess2018292075959-s0004-0000000259377017-0124-s_lc.fits \
  tess2018319095959-s0005-0000000259377017-0125-s_lc.fits; do
  cp "$TMP/source/data/$file" "$DEST/$file"
done
cat > "$DEST/SHA256SUMS" <<'SUMS'
edaa0de029f6fde3d045352887ef1a2950bb9b38fc18075066c81d7638feb695  tess2018263035959-s0003-0000000259377017-0123-s_lc.fits
09f1e69d89dce001e447fbc509b9453f033b2428d183add334b43b93dbc8c93b  tess2018292075959-s0004-0000000259377017-0124-s_lc.fits
739250df0d1ccda4304e01213f1f0f53c24603e3e223ff646157b6721665a9d5  tess2018319095959-s0005-0000000259377017-0125-s_lc.fits
SUMS
(cd "$DEST" && sha256sum -c SHA256SUMS)
printf 'Downloaded pinned TOI-270 d S03-S05 SPOC products from GitHub mirror commit %s\n' "$SOURCE_COMMIT"
printf 'These are a confirmed-planet positive control, not a discovery claim.\n'
