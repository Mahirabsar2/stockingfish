#!/usr/bin/env bash
# Focused deterministic JVM and structural release tests, no Android emulator required.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
CLASSES="${HARNESS_SCRATCH:-$ROOT/build}/stockingfish-test-classes"
mkdir -p "$CLASSES"
javac -d "$CLASSES" src/dev/stockingfish/app/{ChessPosition,GameTracker,StableGate,SessionState,UciEngine,BoardGeometry,FrameTiles,UiState,ThemeTemplates,AnalysisStyle,SessionLog}.java \
    tests/CoreTests.java tests/UiContractTests.java tests/GeometryCli.java tests/ThemeTemplatesTests.java tests/AnalysisTests.java
java -cp "$CLASSES" dev.stockingfish.app.CoreTests
java -cp "$CLASSES" dev.stockingfish.app.UiContractTests
java -cp "$CLASSES" dev.stockingfish.app.ThemeTemplatesTests
java -Djava.io.tmpdir="$CLASSES" -cp "$CLASSES" dev.stockingfish.app.AnalysisTests
python3 tests/test_release.py
