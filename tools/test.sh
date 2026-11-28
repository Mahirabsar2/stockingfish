#!/usr/bin/env bash
# Focused deterministic JVM and structural release tests, no Android emulator required.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
CLASSES="${HARNESS_SCRATCH:-$ROOT/build}/stockingfish-test-classes"
mkdir -p "$CLASSES"
javac -d "$CLASSES" src/dev/stockingfish/app/{ChessPosition,GameTracker,StableGate,SessionState,UciEngine,BoardGeometry,FrameTiles,UiState}.java \
    tests/CoreTests.java tests/UiContractTests.java tests/GeometryCli.java
java -cp "$CLASSES" dev.stockingfish.app.CoreTests
java -cp "$CLASSES" dev.stockingfish.app.UiContractTests
python3 tests/test_release.py
