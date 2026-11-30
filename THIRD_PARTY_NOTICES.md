# Third-party components and build provenance

Stockingfish application source is distributed under GNU GPL v3 or later; see LICENSE. Components below retain their respective licenses. Stockingfish is not affiliated with Chess.com, the Stockfish project or Microsoft.

## Full Stockfish 19

- Upstream: official Stockfish 19. Corresponding source, authors and GPL v3 license: vendor/stockfish/stockfish.
- Embedded full NNUE: src/nn-1a298aa575a0.nnue; SHA256 1a298aa575a085434d29027978dc36867fe9c5bcea9376654b7a8eba1e52dfc2.
- Android build: tools/build-full-engine.sh, delegating to tools/build-engine.sh full. Baseline ARMv8-A/NEON Android PIE, full network embedded in libstockfish.so. No USE_LITE_NET is applied to this role.
- The Full engine recommends the move. It uses Skill Level 20 and UCI_LimitStrength false. Time/depth caps bound computation; no independently measured playing rating is claimed.
- The APK includes Stockfish-COPYING.txt, Stockfish-AUTHORS.txt and Stockfish-Full-PROVENANCE.txt. The separate source archive includes complete corresponding sources, full NNUE and build scripts.

## Stockfish 19 Lite verifier

- Upstream: https://github.com/nmrugg/stockfish.js, v19.0.1, derived from official Stockfish 19. This app compiles its C++ Lite configuration natively; it does not run a JavaScript/WASM engine.
- Complete corresponding engine source: vendor/stockfish-lite/src. Build flags and Android adaptations are recorded in tools/build-engine.sh.
- Exact embedded Lite NNUE: src/nn-61e7af4bb97d.nnue; SHA256 61e7af4bb97d51eeeb25d322916f86513b5cd3a827ce189c98c6e31946f99e5b.
- Authors and GNU GPL v3: vendor/stockfish-lite/AUTHORS and Copying.txt. The APK includes Stockfish-COPYING.txt and Stockfish-Lite-PROVENANCE.txt.
- Android ARM64 build instructions: tools/build-engine.sh. This builds an Android PIE with USE_LITE_NET, baseline ARMv8-A/NEON and the embedded Lite NNUE. The binary is packaged as libstockfish-lite.so so Android extracts it into executable application-native storage. No engine is executed from writable app-data directories by the installed application.
- Lite independently evaluates Full's exact candidate from the same FEN before publication; it does not replace Full's move. Both roles disable UCI_LimitStrength and select Skill Level 20. Elo limits are removed. Full and Lite use different networks; parity is not claimed.

## Fenshot and chess tile model

- Upstream: https://github.com/scoriiu/fenshot.
- Vendored source and MIT license: vendor/fenshot, vendor/fenshot/LICENSE.
- Model: assets/models/chess-tiles-v2.onnx; original copy under vendor/fenshot/packages/fenshot/model.
- The app's Java lattice/geometry pipeline and fail-closed legal-move tracking are in src/dev/stockingfish/app; the model is not treated as universal theme support.
- Preserved original third-party notices: assets/models/ChessVision-THIRD-PARTY-NOTICES.txt and accompanying Fenshot license files.

## ONNX Runtime Android 1.22.0

- Official Maven coordinate: com.microsoft.onnxruntime:onnxruntime-android:1.22.0.
- Official distribution: https://repo.maven.apache.org/maven2/com/microsoft/onnxruntime/onnxruntime-android/1.22.0/onnxruntime-android-1.22.0.aar.
- AAR SHA256: 04a4617a9c797cf49225595e45b5546081cb34c86ac817581141577d3b7dbfe2.
- tools/fetch-deps.sh downloads this exact archive and verifies its digest before extracting classes.jar and ARM64 JNI libraries. No decompiled runtime wrappers are compiled or distributed as application source.
- MIT license and upstream third-party notices are included in assets/ONNXRuntime-LICENSE.txt and assets/ONNXRuntime-ThirdPartyNotices.txt. Retrieved from the jsDelivr mirror of Microsoft's v1.22.0 repository because direct GitHub retrieval returned HTTP 404 in the build environment.

## Android C++ runtime

Stockfish is rebuilt on CI with the Android NDK's static C++ runtime. The phone build can use libc++_shared.so from its Android LLVM toolchain. LLVM's Apache-2.0 license with LLVM exceptions is included in assets/LLVM-LICENSE.txt. tools/build-engine.sh documents both build routes. The NDK's copied shared runtime is retained for compatible phone-built engines; ONNX's official JNI binaries have their own runtime linkage.

## Artwork and fonts

The geometric knight, home board artwork, native icon paths and design tokens were authored for this application. Android's built-in serif, sans-serif and monospace fonts are used; no font files, remote fonts or web UI frameworks are bundled.
