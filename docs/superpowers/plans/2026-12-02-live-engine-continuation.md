# Stockingfish 4.0.0 live-engine continuation

Authority: P-400 in prompts.md, current inline continuation request, and the explicit old-logo correction. No subagents. Do not relabel this verification release as feature-complete.

## Findings

- Move Finder capture currently creates two FULL engine wrappers but searches only the recommender. Played moves are not being passed through the deep analyst's internal pipeline. This is a real missing integration, not merely presentation.
- Capture has legal-history recovery but cannot accept the user's validated midgame FEN/PGN seed.
- UCI results carry a legacy default Best color even when no candidate classification was performed. Do not show that color or label as an actual classification.
- Structured recognition/performance data was written to one export file but not loaded on restart. The focused JVM regression reproduced this; bounded schema-checked JSONL persistence now passes.
- Adaptive launcher references pointed at the new artwork. They now point at the unchanged prior artwork; SHA-256/source contract passed.

## Tasks and acceptance

1. Test and add explicit GameTracker.seed(ChessPosition) plus a pure LiveGameSession history holder. Reject an observed board that cannot be reached from the seed. Append every uniquely recovered legal ply, retain exact hidden FEN state, allow unchanged confirmations without duplicating moves, and do not fabricate unknown earlier moves.
2. Add a dual coordinator classify method backed exclusively by the second FULL engine and DeepAnalysis.analyze. Test that the recommender receives no classification searches and that Book requires the loaded offline reference.
3. Wire capture seed through the existing consent intent. Maintain the same live game, invalidate both searches whenever recognition or position changes, prioritize Move Finder, then classify pending played moves using the independent deep budget. Publish a report only with its exact game/ply identity. Save the captured PGN and report JSON in Room through a bounded integration adapter on the worker, not the UI thread.
4. Expose live game/report state to NativeModel. Preserve the capture board while viewing Deep Analysis. Do not offer a post-game-only action as if live analysis is running. Native local recommendation forecasting must also use the deep analyst's internal candidate comparison, never a fabricated Best label.
5. Improve board-first native hierarchy and remove duplicate navigation. Keep existing theme/accessibility structures and the old launcher artwork. Add source and executable regressions for changed state boundaries; compile Compose in CI.
6. Run core, JNI, source, Room/DataStore/diagnostics, real ONNX/theme fixtures and artifact checks. Update the detailed coverage map, ledger and open work without hiding missing projective/universal-artwork/manual-device requirements. Commit reviewed source on release/4.0.0, build/sign in Actions, verify exact APK/source bytes and public downloads, publish an explicitly labelled verification prerelease.

The full contract remains required. Missing Rust evidence, projective correction, arbitrary obstruction support and unavailable hardware checks are not silently deferred or declared complete. Zero bugs cannot be guaranteed.
