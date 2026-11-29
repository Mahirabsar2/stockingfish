# Stockingfish

Native, offline Android chess analysis for permitted bot/practice sessions. **3.0.0-preview.3** adds Stockfish 19 Lite, board-aligned neon square highlights, an evaluation bar, first-run guidance and five organized destinations including local Logs.

**Preview, not a validated universal recognizer.** Real-device installation, TalkBack/font-scale behavior and the complete Chess.com capture workflow have not been verified for this release. Recognition can abstain. Do not use assistance in games where it is prohibited. The app cannot verify opponent type.

## Downloads

Signed ARM64 APK and a separate source ZIP, excluding APKs, are published as separate tagged GitHub Release assets. Verify SHA256 sums and the signing certificate before installation. Android 8/API26 or newer, ARM64 only. Application ID: dev.stockingfish.rebuild.

GitHub Actions signs the release APK using encrypted repository secrets. Each successful build uploads exactly two artifacts: stockingfish-apk-arm64 (signed APK only) and stockingfish-source (source ZIP without APKs). The private signing key never enters Git or source archives.

## First session

1. Enable Practice mode. Use only a permitted new standard Chess.com bot/practice game.
2. In Setup, allow display over other apps. Notifications and package-name-only app-switch detection have separate controls; accessibility is optional and not used to recognize pieces.
3. Start screen scan in Home, read the disclosure, and approve Android screen sharing. For theme learning, scan an untouched starting board before moves.
4. For custom pieces, use **Learn a fresh board theme** in Home/Setup before capture or **Learn theme** in the notification. Confirm the untouched starting position and bottom side. Source squares receive outlines; destinations receive translucent fills. No SF bubble remains.
5. Stop through Home, the foreground notification, or Android's screen-share control. New approval is required for every subsequent session.

Frames are processed in memory on the phone, never saved or uploaded. Bounded move/error metadata is stored privately on-device; clear it from Logs. No Internet permission, accounts, analytics, shared-storage access, automatic moves or manual position editor. Any board/history uncertainty hides recommendations instead of guessing. Scores are from White's perspective.

## Build

### AndroidHarness on Android ARM64

Install Java 21, aapt2, D8, apksigner, Python 3, curl and clang using the host's approved Android build setup. Compile platform: Android 35. The host supplies PREFIX and HARNESS_SCRATCH; never use another app's private toolchain paths.

```sh
bash tools/test.sh
bash tools/build-engine.sh
UNSIGNED=1 bash tools/build.sh
```

### Linux and GitHub Actions

Install Java21 and Android SDK platform35/build-tools with D8/aapt2/apksigner, plus an Android NDK. Set ANDROID_HOME and ANDROID_NDK_HOME. The workflow uses the runner's already-installed SDK/NDK; it does not silently accept new SDK licenses.

```sh
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/<installed-version>"
bash tools/test.sh
bash tools/build-engine.sh
UNSIGNED=1 bash tools/build.sh
```

`tools/fetch-deps.sh` retrieves the exact official ONNX Runtime 1.22.0 AAR and verifies its SHA256. Full corresponding Stockfish 19 Lite source and its exact NNUE are vendored under `vendor/stockfish-lite`; the older full engine source remains historical and is not packaged. No original APK, decompilation output or build output is required in Git. The source archive includes the required Lite NNUE. Build outputs are ignored.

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
python3 tests/test_release.py build/stockingfish-3.0.0-preview.3-arm64.apk dist/stockingfish-3.0.0-preview.3-source.zip
```

Core tests cover perft 20/400/8902, move history/FEN, confidence/stability, stale-session rejection and UCI score handling. UI-state tests cover consent/readiness, bounded settings and non-fabricated move/confidence labels. Theme calibration tests cover both orientations, ambiguity rejection and transformed positions. Structural tests verify manifest privacy, dependency sources and APK/source contents. The CI model test reads actual classic/blue fixtures; the real-theme test exercises locally downloaded Neo/Neon artwork. These are not a substitute for Android installation or live recognition tests. See [verification notes](docs/verification.md).

The source exporter reads the committed Git tree, adds SOURCE_REVISION.txt, and refuses APKs, native binaries, private keys, dependency caches and runtime/build directories. Published source includes app code/resources, test code, model, complete Stockfish 19 Lite source and NNUE, vendored Fenshot and build instructions.

## Installation security

This Preview is not Play-certified. A fresh signature does not guarantee Play Protect acceptance. **Do not disable Play Protect.** Review source and verify the published hashes and signing certificate before deciding to install. The new release identity might require installing beside, or replacing, an older unrelated build; never delete existing app data without understanding the effect.

## License

Application: GNU GPL v3 or later. Stockfish, Fenshot, ONNX Runtime and LLVM retain their respective notices. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and LICENSE.

## 3.0.0 Preview 3 — move analysis and theme support

- Android API 26+, ARM64. Application ID `dev.stockingfish.rebuild`.
- Practice-only session gate. Capture stays in memory; local logs contain bounded move/error metadata. No network permission, saved screenshots, captured screen text, automatic moves or uploads.
- Stockfish 19 Lite native C++ engine with bundled Lite NNUE. Full strength is the default; optional Elo limits are approximately 1320–3190, and think time is adjustable from 0.1–5 seconds. Elo is an approximate limiter, not a promise of playing strength.
- Square highlights replace arrows: source square outline; destination square outline and translucent fill. Best/Excellent/Great/Brilliant and Book-or-lower colors are local analysis labels, not Chess.com Game Review grades. No draggable SF bubble. The floating highlight layer stays outside interaction; Pause, Learn theme and Stop live in the foreground notification.
- Evaluation uses White's perspective. Main screen shows engine status, candidates and evaluation; Logs stores bounded local metadata only.
- A fresh-start onboarding guide explains consent, controls, supported recognition and uncertainty.

### Classic, Neo and Neon artwork

Automatic CNN recognition remains the default for supported pieces. Explicitly supervised session calibration supports green/purple boards with the actual Chess.com **Neo** (`ejgfv`) and **Neon** artwork. Start an untouched standard bot/practice board before any moves; use the notification's **Learn theme**, confirm the starting position, select the bottom side, keep the board still and unobstructed until learning finishes. Templates stay in memory only; relearn for every screen-share session or artwork change. Uncertain positions, ambiguous reads, overlays covering squares and illegal continuations pause recommendations. Calibration does not infer midgame history.

The workflow tests all 12 actual Neo/Neon pieces on green/purple palettes, both board orientations, and a three-ply position. It does not redistribute Chess.com images. This offline fixture is not a complete physical Chess.com/device test. Android can revoke screen sharing or stop the service, so persistence is subject to Android.

See [verification notes](docs/verification.md).
