# Stockingfish 4.0.0 verification ledger

## Scope and continuity

The user requested inline continuation, no subagents, an actual signed APK and matching source archive. The existing `release/4.0.0` worktree is preserved; root `main` is not the product. Complete historical transcripts are not exposed by chat tools. Available excerpts and project requirements were inspected; no end-to-end transcript claim is made. Plugin SessionStart exit 126 does not stop direct skill/tool use; no plugin installation or global repair was performed.

## Executed evidence (December 1, 2026)

- `bash tools/test.sh` initially passed all inherited JVM/pixel/release contracts after the saved partial legal/EP work. This was not native application compilation.
- Added `DeepPipelineTests.java`; initial compilation failed for the missing owned analysis pipeline and rating provenance methods. After implementation, **12 deep pipeline assertions passed**. The analyst searches before the played move, the actual resulting position and the best resulting position (identical outcomes can be reused). The Move Finder is not used to classify played moves.
- `NativeCoreTests`: **2,900 legal/Chess960/SAN/PGN/EP/UCI assertions passed**. Existing focused legal, tracking, rendering, theme, telemetry, and **151,319 pixel/memory assertions** also executed successfully before the last legacy-source-contract correction.
- `tests/test_native_wiring.py`: initial **3 failures / 1 error** reproduced missing model, fake UI scores, missing Kotlin Room compiler and old workflow. After native wiring, **4/4 contracts passed**. These are source contracts, not an executed Compose screen.
- `tests/test_native_400.py`: initial missing provenance and misplaced rating-label contract failed; after provenance and checking the actual rating owner, **5/5 passed**.
- `tests/test_release.py`: **12/12 source contracts passed** after updating the workflow expectations for the actual 4.0.0 build route. Historical Lite sources remain for history but are excluded from the APK runtime.
- FULL development engine compiled with the phone's ARM64 Clang. The first JNI compile failed from missing Clang builtin-header resolution; using the verified active toolchain resource directory fixed it. The engine was not relabelled: real UCI identity is **Stockfish dev-20261130-39a2bc72**. Actual supported options include Threads, Hash, MultiPV, Skill Level, UCI_Chess960, UCI_LimitStrength, UCI_ShowWDL and EvalFile `nn-684d0e60e71d.nnue`.
- Network SHA-256 verified: `684d0e60e71dc6a995cc5026fa623d46b96ae52931894609e981914cf3dd3d94`. Both process roles execute this same FULL binary. NCM selection and limits: `assets/Stockfish-400-PROVENANCE.txt`.
- Real JNI pipe shared library built. `Full400IntegrationTests` executed with `-Dstockingfish.native=true` against the ARM64 binary: **16/16 assertions passed**. This includes actual independent single/MultiPV searches, identical identities, measured telemetry, no legacy depth cap, White/Black, Deep Analysis played-move ownership, cancellation/restart and Chess960. This is Android-hosted JDK/JNI execution, not installed-APK lifecycle evidence.
- `OpeningCompiler` replayed **3,865 CC0 ECO lines**, indexing **8,243 legal position/move references** from pinned lichess-org/chess-openings commit `48a8c0e733facfdc9a3723fe882e51ec28014074`. No move is Book merely because it is early.
- Gradle executable starts only with a project-local `GRADLE_USER_HOME` and native integrations disabled on this Android host. Installed Gradle 9.9.3 is not the pinned 8.11.1 Android build toolchain; CI native application compilation remains required.

## Release continuation: executed checks and fixes

- Continued inline without subagents from `ff32a63` on `release/4.0.0`. Available numbered-chat excerpts and the approved native design/plan were recovered; full transcripts remain unavailable.
- Actions run `46698288571` failed `lintVitalRelease` because the source manifest hardcoded `android:debuggable`. A focused regression first failed on that attribute. Removed it so Gradle selects the build-variant flag; all **12 release source contracts passed**. Commit `2956057` preserved the fix. The final APK flag must still be inspected.
- Fresh local `tools/test.sh` passed: **35 core, 2,900 native core, 12 deep pipeline, 30 UI, 36 theme calibration, 51 analysis/log, 29 dual-engine, 8 UCI, 21 live tracking, 30 rendering and 151,319 pixel/memory assertions**. Native source contracts **5/5 + 4/4** and setup regressions **42/42** also passed (`build/resume-regressions.log`).
- Actions run `46701283096` successfully compiled the release application, then executed six Robolectric storage tests. Five passed (backup/restore, invalid restore atomicity, Room migration and defaults). `settingsMigrationDoesNotOverwriteNativeValues` failed: expected deep budget `12000`, got `5000`. Root cause: first-run legacy migration called `save(NativeSettings(...))`, overwriting native values with defaults. Replaced that call with an atomic DataStore edit that fills only a missing live budget and records migration. The existing failing test remains unchanged; its green result is pending the next CI run.

## Current continuation review — December 2, 2026

- Fresh `bash tools/test.sh` passed: **35, 2,900, 15, 969, 19, 47, 30, 48, 51, 29, 8, 24, 30 and 151,319** assertions in the listed core, live, diagnostics, analysis, UI, theme, UCI, tracking, rendering and raster suites. Fresh source contracts passed: **5 `test_native_400.py`, 10 `test_native_wiring.py`, and 3 artifact-verifier tests**. The final Python discovery suite passed **79 tests** after the native user-turn contract was added.
- Fresh real fixture checks passed: two ONNX fixtures and all 18 artwork/palette/orientation combinations, including 72 crop-jitter and 72 overlay/current-piece cases. The exact user-supplied artwork files remain unavailable to this runner.
- A new local Move Finder regression first failed because `NativeModel.refreshLive()` searched without checking the user side; the guard now rejects opponent turns before search and the focused source contract passes.
- Manual map was stale after source changes; `python3 tools/code_map.py --write` refreshed it and `--check` plus the 78-test discovery suite then passed. The generated map is a bounded lexical navigation aid, not a call graph.
- Local Gradle reached SDK package validation but cannot complete on this phone without accepting missing Android SDK licenses/packages. No license was accepted silently; GitHub Actions remains the supported release build route.

## Open release gates

No new signed 4.0.0 APK has yet been built from the current revision. Compose compilation/Robolectric, Actions signing/artifact verification, public delivery and installed-device/manual testing remain open. Exact user-supplied Classic/Deep Sea fixtures are not available as workspace files. Rust benefit has not been established; no decorative Rust module was added. Perspective/occlusion/theme universality is not claimed. Short-search classifications explicitly report uncertainty; rating-aware EP is an uncalibrated transparent approximation, never exact Chess.com parity.
