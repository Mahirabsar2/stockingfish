# Verified Stockingfish work

Updated: 2026-12-02
Only executed evidence belongs here. Historical results are labelled as historical; setup results do not prove 4.0.0 application completion.

## Continuity and setup

- `release/4.0.0` branch exists from the verified prior release baseline; older root `main` remains separate.
- Nonsecret backup manifests and disposable restore checks passed; a fresh six-file pre-edit backup was SHA-256 verified at `.setup/backups/20261201T125814Z/`.
- Corrected Phase B vault notes are linked and sourced. Real vault lint: **18 notes, 0 problems**.
- Setup/continuity regression suite: **17/17 tests passed**.
- Existing deterministic application baseline after setup edits: **239 focused JVM assertions**, **151,319 classification/pixel/memory assertions**, **12 Python release tests** passed.
- Project-local `tools/code_map.py` has first-test coverage: **7/7 tests passed**. It writes a deterministic manual lexical map explicitly not Graphify.
- Manual map generation/check executed: **26 Java nodes, 349 identifier references**. Edges are not call/dependency proof.
- Navigation pilot verified three actual code questions against map and source: stale publication, legal confirmation, memory pressure. Output and elapsed measurement recorded in `docs/setup/NAVIGATION_PILOT.json`; token/cost savings unavailable.
- One official Android Compose semantics page was retrieved with HTTP 200 and SHA-256 `863ab5240b113e22afd7305a893119d8da3afc03b590bf6fec30481c5fa8d332`; original summary/provenance recorded in `knowledge/`.
- Executable/platform checks returned OpenJDK 21.0.13.1, D8 9.2.4-dev, aapt2 2.20-android-16.0.0_r4, apksigner 0.9 and API35 `android.jar`.

## Approved minimal C–E closure

- Final combined setup/continuity/map/publication/record tests: **42/42 passed**; smoke, 18-note lint and map freshness passed.
- Narrow source-archive privacy and atomic-publication fix: **12/12 publication tests passed** after reproduced failures; approved notes included, private/generated paths rejected, committed-only bytes retained and an existing archive preserved on failure.
- Six-file C–E disposable restoration passed; nine-file final closure backup SHA-256 verified.
- Selected credential-marker scan covered **482 public text files** without selected matches; not a complete secret audit.
- At the end of setup, P-400 product work was still pending. The setup itself made no plugin/MCP/global setting or application-source change. Later native implementation is recorded below.

## Existing release history — historical, not 4.0.0

- Prior project notes record successful 3.2.0 CI/APK/source verification and release history. Those artifacts are not 4.0.0 and are not relabelled here.
- Existing Java/native/ONNX baseline remains unchanged by setup. It currently includes a FULL recommender plus Lite verifier; replacement with two FULL engines is pending.

## Explicit non-results

No 4.0.0 product code, Compose build, Rust module, dual-FULL runtime, Chess960/all-theme recognition, exact artwork/device test, TalkBack verification, signed 4.0.0 APK or source archive was completed by the setup phases themselves. The continuation below supersedes this historical setup-only status.

## Native continuation — executed evidence, not feature-complete certification

- Run `46707644622` built and signed the native Compose 4.0.0 APK from `cff73cf1cb8cf7bc1b5c2e0ef4c86f1d32d07b0c`; eight Room/DataStore/report tests passed. The previous failed DataStore migration and manifest lint checks were corrected before that successful run.
- Exact downloaded artifacts were verified: package/version/API/debug flag, v2/v3 existing release certificate, stored/aligned resources, ARM64 libraries, embedded full NNUE hash and ZIP integrity. All 719 source entries matched the committed revision; private/generated exclusions passed. Evidence: root `dist/ci-46707644622/verification/VERIFIED.json`.
- Actual engine/JNI libraries extracted from that APK passed **16 real FULL-engine assertions**, not simulated search statistics. Separate processes, actual pinned identity, MultiPV 1/3, deep-owned searches, cancellation/recovery and Chess960 were exercised.
- Adaptive time policy failed compilation while missing, then passed **969 assertions**, including all 960 starting layouts and the 500–2000 ms/user-ceiling contract. Production wiring tests cover both native and capture entry points. Deep analysis budget remains independent.
- Per-square confidence/diagnostics failed compilation while missing, then passed focused tests; masked squares retain unavailable values, orientation follows the same observed pieces, privacy excludes raw messages/PV/account paths, and opt-out/clear/persistence are exercised. A mate-score export regression failed, then passed with separate `mateWhite` and nullable centipawn telemetry.
- The modern/legacy aapt2 compatibility regression passed **3 tests** with 9 invalid release variants rejected. The previous README legacy wording contract now passes without relabelling the actual development engine.
- Fresh current-state core regression passed, including 15 seeded-game, 47 deep-pipeline, 969 adaptive-budget and 19 structured-confidence assertions; 151,319 exact raster/memory assertions also passed. The stale manual map was regenerated and the final Python discovery suite passed 79 tests.
- Fresh real ONNX fixtures and all 18 artwork/palette/orientation combinations, 72 crop-jitter and 72 overlay/current-piece cases passed. These are available fixtures, not the unavailable exact user-supplied Deep Sea artwork.
- The local Move Finder opponent-turn regression failed first, then passed after a production `UciEngine.shouldGuide` guard; native wiring now passes 10 contracts. Original launcher artwork preservation also passes its source-byte contract.
- Current Android build/Robolectric, exact signed Actions artifacts and public release remain required. No installed-device, exact-artwork, low-memory, TalkBack, universal-theme or zero-bug result is claimed.
