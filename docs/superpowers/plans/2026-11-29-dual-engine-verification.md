# Dual-engine recommendation and verification

## Goal
Use the complete Stockfish 19 engine for primary recommendations and Stockfish 19 Lite as an independent verifier before publishing the recommendation. Keep the app offline, practice-only, non-automating and ARM64.

## Contract
- `libstockfish.so`: complete Stockfish 19 with the full embedded NNUE, Skill Level 20 and `UCI_LimitStrength false`. Both engines are locked at maximum strength; remove Elo controls while retaining time/depth controls.
- `libstockfish-lite.so`: Stockfish 19 Lite with its hash-verified Lite NNUE. It verifies the full engine candidate from the same confirmed FEN.
- Full engine chooses the recommendation and MultiPV candidates. Both engines always use Skill Level 20 and UCI_LimitStrength false for published recommendations; saved Elo limits must not weaken either role. Retain thinking-time/depth and appearance controls, and explain the fixed maximum-strength policy.
- Lite searches the same confirmed FEN independently. Use its same-depth candidate score when the full-engine move appears in Lite's complete MultiPV iteration; otherwise search that root move explicitly with UCI searchmoves, requiring the baseline depth before comparing scores. Never substitute Lite's preferred move for the full-engine candidate.
- Verification records Lite's baseline score, candidate score and loss in the mover's perspective. Only near-best moves can receive positive special labels: Best for the verifier's top move; Excellent for a different move losing less than 50 cp; Great for the verified top move at depth 10+ with a 120 cp alternative gap; Brilliant for a non-losing, verified top move at depth 12+ with a searched material sacrifice and a 30 cp gap. These are transparent local heuristics, not Chess.com grades. Losses of 50–99/100–149/150–249/250+ cp become Good/Inaccuracy/Mistake/Blunder; a missed winning chance can become Miss. Book requires an explicit opening line and less than 25 cp loss. Failed, mismatched or canceled verification publishes no recommendation.
- No move is played automatically. The UI states that verification is complete before a recommendation is shown.

## Files
- `tools/build-engine.sh`: build and package the Lite engine.
- `tools/build-full-engine.sh`: compile/package complete Stockfish 19 and verify the full NNUE checksum.
- `tools/build.sh`: require/package both native engines.
- `src/dev/stockingfish/app/UciEngine.java`: engine role and result metadata.
- `src/dev/stockingfish/app/DualEngineAnalysis.java`: sequential full recommendation plus Lite verification and quality policy.
- `src/dev/stockingfish/app/OverlayService.java`: run both engines, publish only verified dual results, close both engines.
- `src/dev/stockingfish/app/MainActivity.java`, UI assets and README: expose both engines and verification state.
- `tests/AnalysisTests.java`, `tests/EngineIntegrationTests.java`, `tests/test_release.py`: regression and artifact contracts.
- `.github/workflows/build.yml`: rebuild both engines and upload exactly two artifacts.

## TDD order
1. Add pure grading/dual-contract tests and release assertions; run them and confirm expected failures.
2. Add the dual analysis policy and full-engine build script; run pure tests.
3. Wire service/UI and compile.
4. Run full engine and Lite native UCI searches, recognition tests, APK/source checks, CI and public release verification.
