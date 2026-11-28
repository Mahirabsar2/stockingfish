# Stockingfish Chess Club implementation plan

> Execute directly in this session. Spec: ../specs/2026-11-28-chess-club-redesign-design.md.

## Global constraints
Preserve native Java, dev.stockingfish.rebuild, offline/no Internet permission, opt-in Practice Mode, fresh MediaProjection approval, fail-closed recommendations and optional metadata-only accessibility. Ship Preview honestly. GitHub source is authoritative; APK and APK-free source ZIP are separate release assets. Never commit keys, passwords, APKs, node_modules, historical decompilation output or .harness state.

## Task 1: Isolate and import complete buildable sources
Create .worktrees/chess-club on release/chess-club from origin/main. Import src, resources, model/notices, tests and engine build source (including exact NNUE). Do not import redundant historical audit/build/tarball data. Add .gitignore, dependency provenance and license notices. Add tests/UiContractTests.java for engine limits and truthful readiness states; run it before UiState exists (expected missing class failure). Add tests/test_release.py for manifest/resources/build/release contract; run before implementation (expected missing files/metadata). Existing CoreTests must continue reporting PASS 35 assertions.

## Task 2: Implement native UI and resources
Add src/dev/stockingfish/app/UiState.java: pure readiness/limits/version state. Add UiKit.java: central colors, shapes, typography, reusable native controls and vector icons. Add BoardPreview.java: a clearly illustrative board motif. Rewrite MainActivity.java with four bottom destinations Home/Setup/Engine/Guide, real permission state, opt-in toggle, capture controls, depth/time sliders and bounded self-test executor. Restore selected destination after configuration recreation. Add styles.xml, strings, vector launcher/notification icon and version metadata. Replace OverlayViews.java with native accessible panel controls and restrained non-touchable arrows; preserve AnalysisPanel.Host interface to OverlayService. Adjust overlay resize bounds if required. Run javac and tests after each meaningful unit. Expected: core + UI tests pass, no missing resources, no fabricated live readings.

## Task 3: Build, dependency and package tooling
Add tools/fetch-deps.sh to obtain pinned official ONNX Runtime Android 1.22.0 and verify SHA256. Extract classes.jar and ARM64 JNI into ignored dependency cache. Add tools/build.sh for aapt2, javac, D8, aligned resource/native ZIP assembly and signing. Use a private release keystore supplied only via environment/password file. Keep engine provenance and full corresponding Stockfish19 sources/NNUE. Support local Termux-derived build and desktop/GitHub Android SDK build-tools. Add tools/test.sh and source archive generator. Expected: all sources compile, aapt2 and D8 succeed, apksigner verify succeeds; archive has no APK/keys/runtime outputs.

## Task 4: Verify runtime core and release contract
Run core/UI/geometry tests, full compile/package, real engine UCI/NNUE analysis from exec-capable scratch, Python release checks, APK manifest/signature/content checks, source ZIP traversal/exclusion checks and SHA256 hashes. Record exact results in docs/verification.md. No privileged runner is connected: installation, TalkBack/font scaling and live screen recognition remain explicitly untested unless actual phone access becomes available. Review complete diff separately; fix critical issues with focused regression tests.

## Task 5: Publish GitHub source and artifacts
Add README with build/install/security/limits/source instructions and .github/workflows/build.yml. Push source branch then fast-forward GitHub main without overwriting its initial commit. Use gh release create/upload for v3.0.0-preview.1 with signed APK, source ZIP, SHA256SUMS and certificate fingerprint. Verify API asset names/size and public download hashes. Expected: requested repository contains all source, release includes separate APK/source downloads, source ZIP has no APK. Report exact links and untested runtime scope.

## File ownership/interfaces
UiState is Android-free and tested on JVM. MainActivity consumes UiState, UiKit and BoardPreview. OverlayViews consumes UiKit and retains attach/update/expanded/opacity/wantedWidth/wantedHeight methods and Host callbacks. OverlayService retains capture/session mechanics. Build.sh consumes fetched ONNX jar/native files, prebuilt or rebuilt engine and source resources; release checks consume its APK/source ZIP. The source archiver uses explicit project paths, not the workspace root.

## Review focus
Permission cancellation/rotation/process recreation; stale engine callbacks after activity/service shutdown; literal misleading scores; tiny overlay controls; engine-library runtime ABI; nativeLib extraction/16KiB alignment; version metadata and no secret/APK in source archive; GitHub history preservation; documented versus actually executed checks.
