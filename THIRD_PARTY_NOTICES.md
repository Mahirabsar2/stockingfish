# Third-party components and build provenance

Stockingfish application source is distributed under GNU GPL v3 or later; see LICENSE. Components below retain their respective licenses. Stockingfish is not affiliated with Chess.com, the Stockfish project or Microsoft.

## Stockfish 19 Lite

- Upstream: https://github.com/nmrugg/stockfish.js, v19.0.1, derived from official Stockfish 19. This app compiles its C++ Lite configuration natively; it does not run a JavaScript/WASM engine.
- Complete corresponding engine source: vendor/stockfish-lite/src. Build flags and Android adaptations are recorded in tools/build-engine.sh.
- Exact embedded Lite NNUE: src/nn-61e7af4bb97d.nnue; SHA256 61e7af4bb97d51eeeb25d322916f86513b5cd3a827ce189c98c6e31946f99e5b.
- Authors and GNU GPL v3: vendor/stockfish-lite/AUTHORS and Copying.txt. The APK includes Stockfish-COPYING.txt and Stockfish-Lite-PROVENANCE.txt.
- Android ARM64 build instructions: tools/build-engine.sh. This builds an Android PIE with USE_LITE_NET, baseline ARMv8-A/NEON and the embedded Lite NNUE. The binary is packaged as libstockfish-lite.so so Android extracts it into executable application-native storage. No engine is executed from writable app-data directories by the installed application.
- Full strength disables UCI_LimitStrength and selects Skill Level 20. Optional UCI Elo limits are estimates, not independently measured ratings or parity with the full-network engine.
- The older vendor/stockfish tree is historical corresponding source, not the engine packaged by this release.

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
