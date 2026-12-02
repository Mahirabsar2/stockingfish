# Stockingfish 4.0.0

Native, offline Android chess analysis for permitted practice, bot and post-game positions. Kotlin/Jetpack Compose replaces the primary HTML UI; a Canvas chessboard, two independent FULL Stockfish processes, JNI transport, Room and DataStore form the new native application.

**Verification prerelease, not a claim that every requirement is finished or the app has no bugs.** Read [the complete prompt recheck](docs/coverage-4.0.0.md) and [executed verification](docs/verification-4.0.0.md). Exact user-supplied Classic/Deep Sea artwork and physical installation/capture/TalkBack/low-memory/rotation have not been tested in this continuation. Projective recognition, universal theme coverage, automatic live Chess960 bootstrap, a measured Rust benefit and several other requirements remain open.

## Android package and delivery

- Android 8/API 26 or newer; ARM64 only. Target API 35.
- Application ID: `dev.stockingfish.rebuild`; version `4.0.0`, code `40000`.
- Existing release certificate SHA-256: `d7626c72454a840c431843c5271cc0b30c0ae9bc351134586a9c48d9ee49064f`.
- GitHub Actions builds/signs with the existing encrypted repository signing identity. Private keys/passwords never enter Git or source ZIPs.
- Exactly two delivery artifacts: `stockingfish-apk-arm64` (signed APK only) and `stockingfish-source` (matching committed source ZIP without APKs).
- Work stays on `release/4.0.0`; prior release history is preserved.

## The two native workspaces

**Move Finder** searches the confirmed local position with MultiPV 1 and a 0.5–2 second adaptive budget. The user setting is a ceiling: a transparent branching/capture/promotion/check heuristic targets about 1 second in normal positions and uses longer time for complex positions, without lowering engine strength. Depth, seldepth, nodes and throughput are never artificially capped. Native output includes SAN/UCI, evaluation, PV and genuine UCI measurements. A separate analyst process can evaluate the recommended resulting position for an explicitly estimated EP comparison.

**Deep Game Analysis** imports or replays a legal PGN and owns its own before/actual-after/best-after searches, rating provenance, mover-normalized Expected Points, explanations and classifications. It does not send evaluations to a third engine or classification AI. Deep time is independently configurable above the live budget. Every completed report retains before/after/best telemetry and can be exported in the local JSON backup. Partial or interrupted analysis remains explicitly partial.

## Engine identity and configuration

Both processes execute the same full upstream development build, `Stockfish dev-20261130-39a2bc72`, an NCM-tracked successor to Stockfish 19, not Stockfish Lite and not a falsely relabelled stable release. Pinned commit: `39a2bc72f9aee59900c6cb8c37c5c7868517e99b`. Embedded full NNUE: `nn-684d0e60e71d.nnue`, SHA-256 `684d0e60e71dc6a995cc5026fa623d46b96ae52931894609e981914cf3dd3d94`.

Defaults are two threads and 256 MB hash per process. Hash can reduce to 128/32 MB for memory safety. Skill is 20, LimitStrength false, Ponder off; no Elo weakening. Separate hashes/process state, search cancellation and coordinated CPU use are preserved. Measured NPS/depth are hardware/position dependent, never a promised phone Elo. See [build provenance](assets/Stockfish-400-PROVENANCE.txt).

NCM's overlapping confidence intervals do not prove one build absolutely strongest. No absolute maximum-strength or maximum-throughput benchmark claim is made.

## First use

1. Open Move Finder for a local starting position. Select White/Black bottom to orient your own side.
2. Tap a source and legal destination, or open Board to enter SAN/UCI, a six-field FEN or PGN. Select a promotion piece when required. Chess960 FEN uses file-letter castling rights.
3. Use Deep Analysis to import a PGN, replay moves and analyze the complete mainline. Ratings/time control are used only if supplied; missing ratings say `Not provided`.
4. Settings contains light/dark/AMOLED, independent time budgets, threads/hash, speech speed/verbosity, minimal highlights, arrow width, reduced motion and diagnostics controls.
5. Export a local JSON backup before clearing game data. Restore validates all rows before appending them atomically. A backup can contain names/sites supplied in PGN; it is not an anonymity guarantee.

## Optional live capture

Use only where assistance is permitted. The app cannot verify opponent type. Fresh Android screen-sharing consent and overlay permission are required; accessibility is optional and never enabled automatically. No screen recording is retained, no automatic moves are played and the runtime has no INTERNET permission.

The live recognizer currently requires standard known-start history. Keep the complete square board visible and still. Theme learning requires an untouched standard starting board. Unknown/ambiguous/low-confidence positions abstain; legal history remains available for bounded recovery. Recommendations cancel immediately on uncertain/changed positions; opponent moves are observed silently. Capture is not equivalent to the complete imported-game Deep Analysis pipeline.

Axis-aligned resize/shift/flip handling and uniquely recoverable limited obstruction exist. Arbitrary cropping, perspective, all piece sets and automatic live Chess960 start detection are not established. Exact Classic/Deep Sea fixtures must still be supplied/tested; generic artwork fixtures do not prove those exact assets.

## Expected Points and classifications

EP is `P(win) + 0.5 * P(draw)`, always compared from the mover's perspective. Stockfish WDL is used when available, with a labelled logistic fallback. Rating adjustment is an **uncalibrated transparent approximation**, not Chess.com's proprietary formula and not an interchangeability claim between platforms.

Only exact zero loss is Best. Shared upper boundaries belong to the less severe interval: (0,.02] Excellent; (.02,.05] Good; (.05,.10] Inaccuracy; (.10,.20] Mistake; above .20 Blunder. Book uses pinned CC0 ECO references; Brilliant/Great/Miss have extra conservative checks. Short, shallow or disagreeing searches explicitly mark uncertainty. Special-grade accuracy still needs a broader known-position/device validation corpus.

## Source build

Pinned Android toolchain: Gradle 8.11.1, JDK 21, compile SDK 35, Kotlin/Compose/Room/DataStore versions in `build.gradle` and `app/build.gradle`. The new full NNUE exceeds GitHub's single-file size limit, so corresponding source includes the exact verified fetch script rather than silently using a different network.

```sh
bash tools/fetch-400-network.sh
bash tools/build-400.sh
gradle --no-daemon :app:assembleRelease
gradle --no-daemon :app:testDebugUnitTest
python3 tools/source-archive.py dist/stockingfish-4.0.0-source.zip
```

Use a compatible Android NDK through `ANDROID_NDK_HOME` on CI. The Android-hosted build script also supports the installed ARM64 compiler; shared-storage directories cannot directly execute native binaries. Do not put signing credentials in the project. Signing is a separate Actions step.

## Tests and artifact verification

```sh
bash tools/test.sh
PYTHONDONTWRITEBYTECODE=1 python3 tests/test_native_400.py
PYTHONDONTWRITEBYTECODE=1 python3 tests/test_native_wiring.py
node tests/js/recognition.cjs
node tests/js/theme-recognition.cjs
python3 tools/code_map.py --write
python3 tools/code_map.py --check
python3 tools/verify-400-artifacts.py APK SOURCE EXPECTED_COMMIT OUTPUT_DIR
```

Real ARM64/JNI integration runs use `tests/Full400IntegrationTests.java` against the actual packaged binary copied to the harness execution scratch. Signature, package/version/debug flag, aligned resources, NNUE, ZIP integrity and every source file's committed bytes are checked separately from the build result. These checks do **not** prove installation/startup or hardware UX.

Full Stockfish 19 development successor is the engine family; the actual verified UCI identity is `Stockfish dev-20261130-39a2bc72`, not stable `Stockfish 19` or Lite.

## Licensing and retained history

The FULL Stockfish source/build scripts and licensing notices ship with corresponding source. Opening references are pinned CC0 lichess-org/chess-openings data. ONNX/recognizer licensing is in `assets/models/` and `THIRD_PARTY_NOTICES.md`. Historical Java/HTML and Lite sources remain in the repository for history; the new APK excludes the Lite library. No third-party chess-app branding or copyrighted artwork is copied as the native identity.
