#!/usr/bin/env bash
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
NET=nn-684d0e60e71d.nnue
OUT="$ROOT/vendor/stockfish-400/src/$NET"
HASH=684d0e60e71dc6a995cc5026fa623d46b96ae52931894609e981914cf3dd3d94
if [[ ! -f "$OUT" ]]; then
    curl --fail --location --retry 3 "https://tests.stockfishchess.org/api/nn/$NET" -o "$OUT.part"
    printf '%s  %s\n' "$HASH" "$OUT.part" | sha256sum -c -
    mv "$OUT.part" "$OUT"
fi
printf '%s  %s\n' "$HASH" "$OUT" | sha256sum -c -
