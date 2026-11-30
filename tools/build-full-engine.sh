#!/usr/bin/env bash
# Build complete Stockfish 19 with its full default NNUE for ARM64 Android.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
bash tools/build-engine.sh full
# Cross-compiled Android executables cannot run on the CI host. Verify UCI on Android separately.
