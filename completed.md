# Verified Stockingfish work

Updated: 2026-12-01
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
- All current P-400 product work remains pending. No new plugin/MCP/global setting or application-source change.

## Existing release history — historical, not 4.0.0

- Prior project notes record successful 3.2.0 CI/APK/source verification and release history. Those artifacts are not 4.0.0 and are not relabelled here.
- Existing Java/native/ONNX baseline remains unchanged by setup. It currently includes a FULL recommender plus Lite verifier; replacement with two FULL engines is pending.

## Explicit non-results

No 4.0.0 product code, Compose build, Rust module, dual-FULL runtime, Chess960/all-theme recognition, exact artwork/device test, TalkBack verification, signed 4.0.0 APK or source archive has been completed in these setup phases.
