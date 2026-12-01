# Stockingfish 4.0.0 manual code map

Status: deterministic manual map; **not a Graphify graph**.
Scope: `src/dev/stockingfish/app`
Source fingerprint: `59afb0b89d22e0ce48f580a3da34fed7c10bb9b144dc10b4b27d24dae4beb223`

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
| Java type | `MainActivity` | `src/dev/stockingfish/app/MainActivity.java` | 36 |
| Java type | `MemoryPolicy` | `src/dev/stockingfish/app/MemoryPolicy.java` | 4 |
| Java type | `NativeEnginePipe` | `src/dev/stockingfish/app/NativeEnginePipe.java` | 6 |
| Java type | `OpeningReference` | `src/dev/stockingfish/app/OpeningReference.java` | 6 |
| Java type | `OverlayCompositor` | `src/dev/stockingfish/app/OverlayCompositor.java` | 4 |
| Java type | `OverlayService` | `src/dev/stockingfish/app/OverlayService.java` | 23 |
| Java type | `PgnGame` | `src/dev/stockingfish/app/PgnGame.java` | 6 |
| Java type | `PieceSilhouette` | `src/dev/stockingfish/app/PieceSilhouette.java` | 6 |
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
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:32` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:106` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:113` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:115` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:116` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:162` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:164` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:165` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:206` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:223` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:230` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:232` |
| `BoardRecognizer` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:234` |
| `BoardRecognizer` | `FrameTiles` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:175` |
| `BoardRecognizer` | `PieceSilhouette` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:207` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:37` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:139` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:141` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:149` |
| `BoardRecognizer` | `ThemeTemplates` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/BoardRecognizer.java:171` |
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
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:119` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:121` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:123` |
| `DeepAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:125` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:54` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:104` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:130` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:141` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:142` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:144` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:152` |
| `DeepAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:156` |
| `DeepAnalysis` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:100` |
| `DeepAnalysis` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:101` |
| `DeepAnalysis` | `OpeningReference` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:118` |
| `DeepAnalysis` | `PgnGame` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:102` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:24` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:52` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:55` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:82` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:106` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:107` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:108` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:109` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:110` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:130` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:131` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:136` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:141` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:150` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:155` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:160` |
| `DeepAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DeepAnalysis.java:168` |
| `DualEngineAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:32` |
| `DualEngineAnalysis` | `AnalysisStyle` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:35` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:23` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:27` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:40` |
| `DualEngineAnalysis` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:41` |
| `DualEngineAnalysis` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:35` |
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
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:40` |
| `DualEngineAnalysis` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/DualEngineAnalysis.java:41` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:10` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:11` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:15` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:18` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:68` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:69` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:84` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:98` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:102` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:103` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:110` |
| `GameTracker` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/GameTracker.java:115` |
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
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:58` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:234` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:243` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:246` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:259` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:285` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:289` |
| `OverlayService` | `BoardRecognizer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:343` |
| `OverlayService` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:146` |
| `OverlayService` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:156` |
| `OverlayService` | `ChessBotAccessibilityService` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:418` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:392` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:393` |
| `OverlayService` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:402` |
| `OverlayService` | `DeepAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:377` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:59` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:357` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:364` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:365` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:371` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:372` |
| `OverlayService` | `DualEngineAnalysis` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:377` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:40` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:232` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:234` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:247` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:252` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:260` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:285` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:295` |
| `OverlayService` | `GameTracker` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:340` |
| `OverlayService` | `HighlightLayer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:50` |
| `OverlayService` | `HighlightLayer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:230` |
| `OverlayService` | `HighlightLayer` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:426` |
| `OverlayService` | `LiveDisplayState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:39` |
| `OverlayService` | `MainActivity` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:91` |
| `OverlayService` | `MemoryPolicy` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:445` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:57` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:185` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:231` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:238` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:241` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:432` |
| `OverlayService` | `OverlayCompositor` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:464` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:88` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:92` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:98` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:148` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:264` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:312` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:342` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:349` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:378` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:383` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:395` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:396` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:435` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:436` |
| `OverlayService` | `SessionLog` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:446` |
| `OverlayService` | `SessionState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:37` |
| `OverlayService` | `StableGate` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:38` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:28` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:69` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:316` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:364` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:365` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:373` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:388` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:389` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:390` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:402` |
| `OverlayService` | `UciEngine` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:409` |
| `OverlayService` | `UiState` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/OverlayService.java:359` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:9` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:11` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:12` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:13` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:14` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:20` |
| `PgnGame` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PgnGame.java:28` |
| `PieceSilhouette` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PieceSilhouette.java:8` |
| `PieceSilhouette` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/PieceSilhouette.java:43` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:38` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:73` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:75` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:103` |
| `ThemeTemplates` | `BoardGeometry` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:125` |
| `ThemeTemplates` | `ChessPosition` | identifier-reference-not-proven-call | `src/dev/stockingfish/app/ThemeTemplates.java:40` |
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
