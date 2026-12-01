# Stockingfish

Native, offline Android chess analysis for permitted bot/practice sessions. **3.2.0** adds the requested ten-color classification palette, proportional neon borders and destination-only fill, observed-piece recoloring, crop-jitter resilience, and a fix for Android incorrectly treating a hidden activity as low memory. It retains event-driven latest-frame tracking, bounded legal recovery, persistent square-aligned highlights, and the session-first interface. **Full Stockfish 19 chooses the move; Stockfish 19 Lite independently evaluates that exact candidate before publication.** Both engines remain at maximum strength. Home, Setup, Engine, Guide and local Logs remain available.

**Not a validated universal recognizer.** Real-device installation, TalkBack/font-scale behavior and the complete Chess.com capture workflow have not been verified for this build. Version 3.2.0 identifies this release, not a claim that all device workflows are certified. Recognition can abstain. Do not use assistance in games where it is prohibited. The app cannot verify opponent type.

## Downloads

Signed ARM64 APK and a separate source ZIP, excluding APKs, are published as separate tagged GitHub Release assets. Verify SHA256 sums and the signing certificate before installation. Android 8/API26 or newer, ARM64 only. Application ID: dev.stockingfish.rebuild.

GitHub Actions signs the release APK using encrypted repository secrets. Each successful build uploads exactly two artifacts: stockingfish-apk-arm64 (signed APK only) and stockingfish-source (source ZIP without APKs). The private signing key never enters Git or source archives.

## First session

1. Enable Practice mode. Use only a permitted new standard Chess.com bot/practice game.
2. In Setup, allow display over other apps. Notifications and package-name-only app-switch detection have separate controls. Accessibility is optional and not used to recognize pieces. Exact solid piece colors also have an opt-in accessibility-overlay setting; ordinary Android overlays are limited to 79% window opacity.
3. Start screen scan in Home, read the disclosure, and approve Android screen sharing. For theme learning, scan an untouched starting board before moves.
4. For custom pieces, use **Learn a fresh board theme** in Home/Setup before capture or **Learn theme** in the notification. Confirm the untouched starting position and bottom side. Source squares receive outlines; destinations receive translucent fills. No SF bubble remains.
5. Stop through Home, the foreground notification, or Android's screen-share control. New approval is required for every subsequent session.

Frames are processed in memory on the phone, never saved or uploaded. Bounded move/error metadata is stored privately on-device; clear it from Logs. No Internet permission, accounts, analytics, shared-storage access, automatic moves or manual position editor. Any board/history uncertainty hides recommendations instead of guessing. Scores are from White's perspective.

## Build

### AndroidHarness on Android ARM64

Install Java 21, aapt2, D8, apksigner, Python 3, curl and clang using the host's approved Android build setup. Compile platform: Android 35. The host supplies PREFIX and HARNESS_SCRATCH; never use another app's private toolchain paths.

```sh
bash tools/test.sh
bash tools/build-full-engine.sh
bash tools/build-engine.sh lite
UNSIGNED=1 bash tools/build.sh
```

### Linux and GitHub Actions

Install Java21 and Android SDK platform35/build-tools with D8/aapt2/apksigner, plus an Android NDK. Set ANDROID_HOME and ANDROID_NDK_HOME. The workflow uses the runner's already-installed SDK/NDK; it does not silently accept new SDK licenses.

```sh
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/<installed-version>"
bash tools/test.sh
bash tools/build-full-engine.sh
bash tools/build-engine.sh lite
UNSIGNED=1 bash tools/build.sh
```

`tools/fetch-deps.sh` retrieves the exact official ONNX Runtime 1.22.0 AAR and verifies its SHA256. Complete Full Stockfish 19 source and its 98.5 MB full NNUE are under `vendor/stockfish/stockfish`; the independent Stockfish 19 Lite source/network are under `vendor/stockfish-lite`. Both engines are rebuilt and packaged, as `libstockfish.so` and `libstockfish-lite.so`. The complete corresponding sources, networks, authors and build scripts are included in the source ZIP. No original APK or decompilation output is required; build outputs are ignored.

For a signed local build, provide the existing private release keystore and password file outside the checkout:

```sh
KEYSTORE=/private/stockingfish-release.jks \
KS_ALIAS=stockingfish \
KS_PASS_FILE=/private/stockingfish-release.pass \
bash tools/build.sh
```

The GitHub Actions workflow signs with encrypted repository secrets before uploading the signed APK-only artifact. Losing the signing key prevents compatible updates; back it up privately.

## Tests and source export

```sh
bash tools/test.sh
python3 tools/source-archive.py
python3 tests/test_release.py build/stockingfish-3.2.0-arm64.apk dist/stockingfish-3.2.0-source.zip
```

Core tests cover perft 20/400/8902, move history/FEN, confidence/stability, stale-session rejection and UCI score handling. UI-state tests cover consent/readiness, bounded settings and non-fabricated move/confidence labels. Theme calibration tests cover both orientations, ambiguity rejection and transformed positions. Structural tests verify manifest privacy, dependency sources and APK/source contents. The CI model test reads actual classic/blue fixtures; the real-theme test exercises locally downloaded Neo/Neon artwork. These are not a substitute for Android installation or live recognition tests. See [verification notes](docs/verification.md).

The source exporter reads the committed Git tree, adds SOURCE_REVISION.txt, and refuses APKs, native binaries, private keys, dependency caches and runtime/build directories. Published source includes app code/resources, test code, model, complete Full Stockfish 19 and Lite sources and both NNUEs, vendored Fenshot and build instructions.

## Installation security

This build is not Play-certified. A fresh signature does not guarantee Play Protect acceptance. **Do not disable Play Protect.** Review source and verify the published hashes and signing certificate before deciding to install. The new release identity might require installing beside, or replacing, an older unrelated build; never delete existing app data without understanding the effect.

## License

Application: GNU GPL v3 or later. Stockfish, Fenshot, ONNX Runtime and LLVM retain their respective notices. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and LICENSE.

## 3.0.0 — corrected dual-engine analysis and theme support

- Android API 26+, ARM64. Application ID `dev.stockingfish.rebuild`.
- Practice-only session gate. Capture stays in memory; local logs contain bounded move/error metadata. No network permission, saved screenshots, captured screen text, automatic moves or uploads.
- Full Stockfish 19 with its full NNUE recommends at Skill Level 20, with UCI_LimitStrength false. Lite independently searches the same FEN at maximum strength. The Elo slider is removed; legacy Elo preferences have no effect. Time (0.1–5 seconds per search) and depth (4–20) remain adjustable. Search caps affect depth, not an Elo target. Full uses one principal line to avoid dividing its recommendation budget; Lite uses up to three lines for comparison.
- Lite verifies Full's exact candidate from a complete same-depth MultiPV iteration, or searches that root move explicitly at the baseline depth. It never replaces the Full engine's move. Expect two searches, sometimes three; verification failures, stale results and uncertain boards publish no recommendation. UI health checks exercise both engines, not only Lite.
- Best/Excellent/Great/Brilliant are disclosed local heuristics, not Chess.com grades. Positive special labels require verified near-best scores; Great requires a searched alternative gap and depth 10+, Brilliant requires depth 12+, a non-losing searched material sacrifice and an alternative gap. Without a same-depth runner, no gap is invented. Book requires one of the explicitly stored opening lines. Good and below use the brown palette.
- Each result stores Full's move/score separately from Lite's candidate score/loss. White/Black perspective is converted once. The bar uses Lite's verified score. Observed moves not verified before play are logged without a fabricated grade.
- Square highlights replace arrows: source square outline; destination square outline and translucent fill. Best/Excellent/Great/Brilliant and Book-or-lower colors are local analysis labels, not Chess.com Game Review grades. No draggable SF bubble. The floating highlight layer stays outside interaction; Pause, Learn theme and Stop live in the foreground notification.
- Evaluation uses White's perspective. Main screen shows engine status, candidates and evaluation; Logs stores bounded local metadata only.
- A fresh-start onboarding guide explains consent, controls, supported recognition and uncertainty.

### Classic, Neo and Neon artwork

Automatic CNN recognition remains the default for supported pieces. Explicitly supervised session calibration supports green/purple boards with the actual Chess.com **Neo** (`ejgfv`) and **Neon** artwork. Start an untouched standard bot/practice board before any moves; use the notification's **Learn theme**, confirm the starting position, select the bottom side, keep the board still and unobstructed until learning finishes. Templates stay in memory only; relearn for every screen-share session or artwork change. Uncertain positions, ambiguous reads, overlays covering squares and illegal continuations pause recommendations. Calibration does not infer midgame history.

Classic (green/ivory with white/black pieces) and Deep Sea (textured aqua/cream with pink/navy pieces) use the same session-learning path. Before the first move, use Learn a fresh board theme and choose the bottom side. Relearn after switching themes; samples are not carried across artwork or screen-share sessions. The app does not identify a piece from its color alone, and it does not replace the selected website artwork.

The workflow tests all 12 actual Classic/Neo/Neon pieces on green/purple palettes and a synthetic textured aqua palette, both board orientations, and a three-ply position, including crop jitter and persistent-overlay reconstruction. A regression prevents repeating blue-square texture from being recolored as part of a pink piece. These fixtures do not establish byte-exact compatibility with the user's Deep Sea tiles; those image files were not available to the test runner. Research artwork is not redistributed. This offline fixture is not a complete physical Chess.com/device test. Android can revoke screen sharing or stop the service, so persistence is subject to Android.

### Live tracking and stable rendering

The capture listener continuously drains `ImageReader` and keeps only the latest pending image. Recognition and bounded legal replay run off the main thread; a static image is rechecked without hiding the overlay. This is event-driven live tracking, not a claim of 60-fps inference. A known paint fingerprint reconstructs only the app's own alpha-blended pixels from the current capture; historical board pixels are never substituted.

Transient uncertainty preserves legal history. Current move guidance expires after 1.2 seconds without confirmation, or immediately when a changed placement is observed. A previous evaluation is explicitly labelled and expires after 10 seconds without a confirmed board. Reacquisition continues; an uncertain frame does not stop the service. Recovery can reconcile up to four missed plies from a known position only when the legal state is unique and the bounded search completes. Unknown midgame history still requires a fresh standard game.

Capture and highlights use physical-pixel coordinates, one stabilized source-resolution grid and an explicit window origin. At the 192px reference cell size, classification borders are 3px, with 12px primary and 22px/45% secondary outer glows; destination fill is 30%. Dimensions scale with the detected cell size. Source-piece pixels use the exact classification RGB, not a square-wide tint. Ordinary Android overlays reduce the whole window to 79% opacity; opt-in exact mode uses an accessibility-owned trusted overlay. No accessibility settings are enabled automatically. An opaque captured source square is explicitly unknown and can be resolved only against a unique legal continuation of confirmed history, never by copying old screenshot pixels. Actual hardware compositor behavior, full-game endurance, rotation and pixel alignment still require device testing.

See [verification notes](docs/verification.md).
