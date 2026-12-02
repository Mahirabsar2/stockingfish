#!/usr/bin/env bash
# Focused deterministic JVM and structural release tests, no Android emulator required.
set -euo pipefail
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
CLASSES="${HARNESS_SCRATCH:-$ROOT/build}/stockingfish-test-classes"
mkdir -p "$CLASSES"
javac -d "$CLASSES" src/dev/stockingfish/app/{ChessPosition,LiveSearchBudget,PgnGame,LiveGameSession,DeepAnalysis,OpeningReference,NativeEnginePipe,GameTracker,StableGate,SessionState,RecognitionConfidence,UciEngine,DualEngineAnalysis,BoardGeometry,FrameTiles,UiState,ThemeTemplates,AnalysisStyle,SessionLog,LiveDisplayState,ViewportTransform,OverlayCompositor,ClassificationRaster,MemoryPolicy,PieceSilhouette}.java \
    tests/CoreTests.java tests/LiveGameSessionTests.java tests/DeepPipelineTests.java tests/UiContractTests.java tests/GeometryCli.java tests/ThemeTemplatesTests.java tests/AnalysisTests.java tests/DualEngineAnalysisTests.java tests/UciTranscriptTests.java tests/EngineIntegrationTests.java tests/LiveTrackingTests.java tests/LiveRenderingTests.java tests/OverlayFixtureTests.java tests/ClassificationRasterTests.java tests/NativeCoreTests.java tests/LiveSearchBudgetTests.java tests/ConfidenceDiagnosticsTests.java
java -cp "$CLASSES" dev.stockingfish.app.CoreTests
java -cp "$CLASSES" dev.stockingfish.app.NativeCoreTests
java -cp "$CLASSES" dev.stockingfish.app.LiveGameSessionTests
java -cp "$CLASSES" dev.stockingfish.app.LiveSearchBudgetTests
java -Djava.io.tmpdir="$CLASSES" -cp "$CLASSES" dev.stockingfish.app.ConfidenceDiagnosticsTests
java -cp "$CLASSES" dev.stockingfish.app.DeepPipelineTests
java -cp "$CLASSES" dev.stockingfish.app.UiContractTests
java -cp "$CLASSES" dev.stockingfish.app.ThemeTemplatesTests
java -Djava.io.tmpdir="$CLASSES" -cp "$CLASSES" dev.stockingfish.app.AnalysisTests
java -cp "$CLASSES" dev.stockingfish.app.DualEngineAnalysisTests
java -cp "$CLASSES" dev.stockingfish.app.UciTranscriptTests
java -cp "$CLASSES" dev.stockingfish.app.LiveTrackingTests
java -cp "$CLASSES" dev.stockingfish.app.LiveRenderingTests
java -cp "$CLASSES" dev.stockingfish.app.ClassificationRasterTests
python3 tests/test_release.py
PYTHONDONTWRITEBYTECODE=1 python3 tests/test_artifact_verifier.py
