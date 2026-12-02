# Stockingfish 4.0.0 manual code map

Status: deterministic manual map; **not a Graphify graph**.
Scope: `src/dev/stockingfish/app`
Source fingerprint: `5baf33d2409a756348871fe8e17a6e53643f59aacf8ef038424b7b603e264a39`

## Refresh

```sh
python3 tools/code_map.py --write
python3 tools/code_map.py --check
```

## Limits

- Manual deterministic map, not a Graphify graph.
- Edges are identifier references only; not call, control-flow, inheritance or runtime-dependency proof.
- Generated, vendored, test and binary trees are excluded.

## Nodes

| Type | Name | Path | Line |
|---|---|---|---:|
| Java type | `AnalysisStyle` | `src/dev/stockingfish/app/AnalysisStyle.java` | 4 |
| Java type | `BoardGeometry` | `src/dev/stockingfish/app/BoardGeometry.java` | 6 |
| Java type | `BoardPreview` | `src/dev/stockingfish/app/BoardPreview.java` | 11 |
| Java type | `BoardRecognizer` | `src/dev/stockingfish/app/BoardRecognizer.java` | 12 |
| Java type | `ChessBotAccessibilityService` | `src/dev/stockingfish/app/ChessBotAccessibilityService.java` | 8 |
| Java type | `ChessPosition` | `src/dev/stockingfish/app/ChessPosition.java` | 6 |
| Java type | `ClassificationRaster` | `src/dev/stockingfish/app/ClassificationRaster.java` | 4 |
| Java type | `ControlPanel` | `src/dev/stockingfish/app/ControlPanel.java` | 18 |
| Java type | `DeepAnalysis` | `src/dev/stockingfish/app/DeepAnalysis.java` | 8 |
| Java type | `DualEngineAnalysis` | `src/dev/stockingfish/app/DualEngineAnalysis.java` | 8 |
| Java type | `FrameTiles` | `src/dev/stockingfish/app/FrameTiles.java` | 4 |
| Java type | `GameTracker` | `src/dev/stockingfish/app/GameTracker.java` | 6 |
| Java type | `HighlightLayer` | `src/dev/stockingfish/app/OverlayViews.java` | 12 |
| Java type | `LiveDisplayState` | `src/dev/stockingfish/app/LiveDisplayState.java` | 4 |
| Java type | `LiveGameSession` | `src/dev/stockingfish/app/LiveGameSession.java` | 4 |
| Java type | `LiveSearchBudget` | `src/dev/stockingfish/app/LiveSearchBudget.java` | 11 |
| Java type | `MainActivity` | `src/dev/stockingfish/app/MainActivity.java` | 36 |
| Java type | `MemoryPolicy` | `src/dev/stockingfish/app/MemoryPolicy.java` | 4 |
| Java type | `NativeEnginePipe` | `src/dev/stockingfish/app/NativeEnginePipe.java` | 6 |
| Java type | `OpeningReference` | `src/dev/stockingfish/app/OpeningReference.java` | 6 |
| Java type | `OverlayCompositor` | `src/dev/stockingfish/app/OverlayCompositor.java` | 4 |
| Java type | `OverlayService` | `src/dev/stockingfish/app/OverlayService.java` | 23 |
| Java type | `PgnGame` | `src/dev/stockingfish/app/PgnGame.java` | 6 |
| Java type | `PieceSilhouette` | `src/dev/stockingfish/app/PieceSilhouette.java` | 6 |
| Java type | `RecognitionConfidence` | `src/dev/stockingfish/app/RecognitionConfidence.java` | 4 |
| Java type | `SessionLog` | `src/dev/stockingfish/app/SessionLog.java` | 12 |
| Java type | `SessionState` | `src/dev/stockingfish/app/SessionState.java` | 4 |
| Java type | `StableGate` | `src/dev/stockingfish/app/StableGate.java` | 4 |
| Java type | `ThemeTemplates` | `src/dev/stockingfish/app/ThemeTemplates.java` | 11 |
| Java type | `UciEngine` | `src/dev/stockingfish/app/UciEngine.java` | 7 |
| Java type | `UiKit` | `src/dev/stockingfish/app/UiKit.java` | 22 |
| Java type | `UiState` | `src/dev/stockingfish/app/UiState.java` | 4 |
| Java type | `ViewportTransform` | `src/dev/stockingfish/app/ViewportTransform.java` | 4 |

## Identifier-reference edges

| From | To | Evidence | Location |
|---|---|---|---|
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:53` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:65` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:76` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:82` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:84` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:85` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:93` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:110` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:111` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:123` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:126` |
| `AnalysisStyle` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:127` |
| `AnalysisStyle` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:17` |
| `AnalysisStyle` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:18` |
| `AnalysisStyle` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:19` |
| `AnalysisStyle` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/AnalysisStyle.java:112` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:19` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:28` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:41` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:42` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:43` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:44` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:45` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:46` |
| `BoardPreview` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardPreview.java:48` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:34` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:110` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:117` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:119` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:120` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:166` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:168` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:169` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:220` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:238` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:245` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:247` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:249` |
| `BoardRecognizer` | `FrameTiles` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:182` |
| `BoardRecognizer` | `PieceSilhouette` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:221` |
| `BoardRecognizer` | `RecognitionConfidence` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:18` |
| `BoardRecognizer` | `RecognitionConfidence` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:21` |
| `BoardRecognizer` | `RecognitionConfidence` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:41` |
| `BoardRecognizer` | `RecognitionConfidence` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:177` |
| `BoardRecognizer` | `RecognitionConfidence` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:212` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:39` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:143` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:145` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:153` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:175` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:176` |
| `ChessBotAccessibilityService` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ChessBotAccessibilityService.java:19` |
| `ChessBotAccessibilityService` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ChessBotAccessibilityService.java:21` |
| `ChessBotAccessibilityService` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ChessBotAccessibilityService.java:17` |
| `ControlPanel` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ControlPanel.java:26` |
| `ControlPanel` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ControlPanel.java:64` |
| `ControlPanel` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ControlPanel.java:56` |
| `ControlPanel` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ControlPanel.java:57` |
| `ControlPanel` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ControlPanel.java:74` |
| `ControlPanel` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ControlPanel.java:75` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:10` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:11` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:13` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:14` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:15` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:16` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:126` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:128` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:130` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:132` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:54` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:111` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:137` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:150` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:151` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:153` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:161` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:165` |
| `DeepAnalysis` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:100` |
| `DeepAnalysis` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:102` |
| `DeepAnalysis` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:103` |
| `DeepAnalysis` | `OpeningReference` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:125` |
| `DeepAnalysis` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:109` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:24` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:52` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:55` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:82` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:113` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:114` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:115` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:116` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:117` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:137` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:139` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:145` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:150` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:159` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:164` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:169` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:177` |
| `DualEngineAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:32` |
| `DualEngineAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:35` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:22` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:23` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:27` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:45` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:46` |
| `DualEngineAnalysis` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:35` |
| `DualEngineAnalysis` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:39` |
| `DualEngineAnalysis` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:41` |
| `DualEngineAnalysis` | `LiveSearchBudget` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:22` |
| `DualEngineAnalysis` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:39` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:11` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:20` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:22` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:25` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:26` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:28` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:29` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:30` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:31` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:32` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:37` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:45` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:46` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:10` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:11` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:15` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:17` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:23` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:73` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:74` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:89` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:103` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:107` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:108` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:115` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:120` |
| `HighlightLayer` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:70` |
| `HighlightLayer` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:71` |
| `HighlightLayer` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:77` |
| `HighlightLayer` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:127` |
| `HighlightLayer` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:41` |
| `HighlightLayer` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:69` |
| `HighlightLayer` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:72` |
| `HighlightLayer` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:73` |
| `HighlightLayer` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:75` |
| `HighlightLayer` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:76` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:22` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:28` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:35` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:95` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:98` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:99` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:100` |
| `HighlightLayer` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:162` |
| `HighlightLayer` | `PieceSilhouette` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:75` |
| `HighlightLayer` | `PieceSilhouette` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:76` |
| `HighlightLayer` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:16` |
| `HighlightLayer` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:36` |
| `HighlightLayer` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:41` |
| `HighlightLayer` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:68` |
| `HighlightLayer` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayViews.java:140` |
| `LiveGameSession` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveGameSession.java:7` |
| `LiveGameSession` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveGameSession.java:10` |
| `LiveGameSession` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveGameSession.java:5` |
| `LiveGameSession` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveGameSession.java:6` |
| `LiveGameSession` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveGameSession.java:8` |
| `LiveGameSession` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveGameSession.java:15` |
| `LiveSearchBudget` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveSearchBudget.java:12` |
| `LiveSearchBudget` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveSearchBudget.java:14` |
| `LiveSearchBudget` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/LiveSearchBudget.java:18` |
| `MainActivity` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:269` |
| `MainActivity` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:413` |
| `MainActivity` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:482` |
| `MainActivity` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:573` |
| `MainActivity` | `ControlPanel` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:50` |
| `MainActivity` | `ControlPanel` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:240` |
| `MainActivity` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:53` |
| `MainActivity` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:569` |
| `MainActivity` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:571` |
| `MainActivity` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:575` |
| `MainActivity` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:577` |
| `MainActivity` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:619` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:65` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:197` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:312` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:313` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:316` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:318` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:327` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:360` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:470` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:472` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:474` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:475` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:476` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:479` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:505` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:521` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:542` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:548` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:551` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:552` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:556` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:557` |
| `MainActivity` | `OverlayService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:562` |
| `MainActivity` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:64` |
| `MainActivity` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:395` |
| `MainActivity` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:402` |
| `MainActivity` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:312` |
| `MainActivity` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:318` |
| `MainActivity` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:333` |
| `MainActivity` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:570` |
| `MainActivity` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:571` |
| `MainActivity` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:573` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:77` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:78` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:81` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:82` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:102` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:103` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:116` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:133` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:134` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:136` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:139` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:152` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:153` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:155` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:159` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:173` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:174` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:176` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:178` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:180` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:183` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:185` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:186` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:187` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:188` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:195` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:196` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:200` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:201` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:202` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:207` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:209` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:216` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:217` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:219` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:225` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:226` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:231` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:232` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:234` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:244` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:246` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:247` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:251` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:258` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:264` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:265` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:266` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:268` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:270` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:271` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:273` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:274` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:276` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:277` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:278` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:286` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:287` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:288` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:290` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:293` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:295` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:297` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:300` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:302` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:304` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:373` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:376` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:385` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:389` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:397` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:418` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:425` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:426` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:427` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:436` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:437` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:440` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:441` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:444` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:445` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:448` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:450` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:451` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:452` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:455` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:458` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:461` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:464` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:465` |
| `MainActivity` | `UiKit` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:602` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:139` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:270` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:277` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:325` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:432` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:433` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:470` |
| `MainActivity` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/MainActivity.java:591` |
| `OpeningReference` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OpeningReference.java:8` |
| `OpeningReference` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OpeningReference.java:23` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:64` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:246` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:255` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:258` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:276` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:302` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:306` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:364` |
| `OverlayService` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:158` |
| `OverlayService` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:168` |
| `OverlayService` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:475` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:347` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:449` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:450` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:459` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:33` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:34` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:37` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:405` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:412` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:416` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:426` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:65` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:378` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:388` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:389` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:395` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:396` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:405` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:46` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:244` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:246` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:259` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:264` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:269` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:277` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:302` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:312` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:361` |
| `OverlayService` | `HighlightLayer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:56` |
| `OverlayService` | `HighlightLayer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:242` |
| `OverlayService` | `HighlightLayer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:483` |
| `OverlayService` | `LiveDisplayState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:45` |
| `OverlayService` | `LiveGameSession` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:36` |
| `OverlayService` | `LiveGameSession` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:140` |
| `OverlayService` | `MainActivity` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:97` |
| `OverlayService` | `MemoryPolicy` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:502` |
| `OverlayService` | `OpeningReference` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:143` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:63` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:197` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:243` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:250` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:253` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:489` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:521` |
| `OverlayService` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:36` |
| `OverlayService` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:139` |
| `OverlayService` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:382` |
| `OverlayService` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:424` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:94` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:98` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:104` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:160` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:271` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:281` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:331` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:363` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:370` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:401` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:419` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:435` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:452` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:453` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:492` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:493` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:503` |
| `OverlayService` | `SessionState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:43` |
| `OverlayService` | `StableGate` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:44` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:28` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:75` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:335` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:388` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:389` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:397` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:400` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:445` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:446` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:447` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:459` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:466` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:9` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:11` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:12` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:13` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:14` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:20` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:28` |
| `PieceSilhouette` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PieceSilhouette.java:8` |
| `PieceSilhouette` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PieceSilhouette.java:43` |
| `RecognitionConfidence` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/RecognitionConfidence.java:33` |
| `SessionLog` | `RecognitionConfidence` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/SessionLog.java:49` |
| `SessionLog` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/SessionLog.java:56` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:41` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:76` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:78` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:116` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:138` |
| `ThemeTemplates` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:43` |
| `UciEngine` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:16` |
| `UciEngine` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:17` |
| `UciEngine` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:18` |
| `UciEngine` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:25` |
| `UciEngine` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:50` |
| `UciEngine` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:25` |
| `UciEngine` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:48` |
| `UciEngine` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:13` |
| `UciEngine` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:7` |
| `UciEngine` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:16` |
| `UciEngine` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:18` |
| `UciEngine` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:27` |
| `UciEngine` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:33` |
| `UciEngine` | `NativeEnginePipe` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:28` |
| `UciEngine` | `NativeEnginePipe` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:42` |
| `UciEngine` | `NativeEnginePipe` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:53` |
| `UciEngine` | `NativeEnginePipe` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:54` |
| `UciEngine` | `NativeEnginePipe` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UciEngine.java:55` |
| `UiState` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UiState.java:11` |
| `UiState` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/UiState.java:27` |
| `ViewportTransform` | `ClassificationRaster` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ViewportTransform.java:13` |

This map is a navigation aid. It is not a call graph, dependency proof, security audit or runtime behavior model.
