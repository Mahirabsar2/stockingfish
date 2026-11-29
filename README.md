# Stockingfish

Native, offline Android chess analysis for permitted bot/practice sessions. **3.0.0-preview.2** introduces a complete Chess Club redesign: ink-dark surfaces, ivory serif headings, sage accents, four native destinations, accessible overlay controls and a quiet move-arrow layer.

**Preview, not a validated universal recognizer.** Real-device installation, TalkBack/font-scale behavior and the complete Chess.com capture workflow have not been verified for this release. Recognition can abstain. Do not use assistance in games where it is prohibited. The app cannot verify opponent type.

## Downloads

Signed ARM64 APK and a separate complete source ZIP, excluding APKs, are published under [GitHub Releases](https://github.com/Mahirabsar2/stockingfish/releases). SHA256SUMS.txt and SIGNING-CERTIFICATE.txt identify each release. Android 8/API26 or newer, ARM64 only. Application ID: dev.stockingfish.rebuild.

GitHub Actions signs the release APK using encrypted repository secrets. Each successful release-branch build uploads exactly two artifacts: stockingfish-apk-arm64 (signed APK only) and stockingfish-source (source ZIP without APKs). The private signing key never enters Git or source archives.

## First session

1. Enable Practice mode. Use only a permitted new standard Chess.com bot/practice game.
2. In Setup, allow display over other apps. Notifications and package-name-only app-switch detection have separate controls; accessibility is optional and not used to recognize pieces.
3. Start screen scan in Home, read the disclosure, and approve Android screen sharing.
4. Open the new practice board before moves are played. At most two initial plies can be recovered.
5. Drag the SF chip, tap to expand, drag the title to move the panel. Minimize, opacity and resize controls stay out of the board's way.
6. Stop through Home, the persistent notification, or Android's screen-share control. New approval is required for every subsequent session.

Frames are processed in memory on the phone, never saved or uploaded. No Internet permission, accounts, analytics, storage access, automatic moves or manual position editor. Any board/history uncertainty hides recommendations instead of guessing. Scores are from White's perspective.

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

`tools/fetch-deps.sh` retrieves the exact official ONNX Runtime1.22.0 AAR and verifies its SHA256. Full corresponding Stockfish19 source and exact NNUE are vendored. No original APK, decompilation output, prebuilt engine, keystore or build output is required in Git. Build outputs are ignored.

To sign a release, provide private files outside the checkout:

```sh
KEYSTORE=/private/stockingfish-release.jks \
KS_ALIAS=stockingfish \
KS_PASS_FILE=/private/stockingfish-release.pass \
bash tools/build.sh
```

Alternatively sign the exact unsigned GitHub Actions APK with apksigner using those private files. Verify the signature, package metadata and native contents before publishing. Losing the signing key prevents compatible updates; back it up privately.

## Tests and source export

```sh
bash tools/test.sh
python3 tools/source-archive.py
python3 tests/test_release.py build/stockingfish-3.0.0-preview.2-arm64-unsigned.apk dist/stockingfish-3.0.0-preview.2-source.zip
```

Core tests cover perft20/400/8902, move history/FEN, confidence/stability, stale-session rejection and UCI score handling. UI-state tests cover consent/readiness, bounded settings and non-fabricated move/confidence labels. Structural tests verify manifest privacy, dependency sources and APK/source contents. These are not a substitute for Android installation or live recognition tests. See [verification notes](docs/verification.md).

The source exporter reads the committed Git tree, adds SOURCE_REVISION.txt, and refuses APKs, native binaries, private keys, dependency caches and runtime/build directories. Published source includes app code/resources, test code, model, full Stockfish source/NNUE, vendored Fenshot and build instructions.

## Installation security

This Preview is not Play-certified. A fresh signature does not guarantee Play Protect acceptance. **Do not disable Play Protect.** Review source and verify the published hashes and signing certificate before deciding to install. The new release identity might require installing beside, or replacing, an older unrelated build; never delete existing app data without understanding the effect.

## License

Application: GNU GPL v3 or later. Stockfish, Fenshot, ONNX Runtime and LLVM retain their respective notices. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and LICENSE.

## Preview 2 stability update

Persistent floating panel; scan-driven hiding removed. Captured arrows are disabled to avoid obscuring pieces. Move the panel outside the board. Grid geometry is reported even when the CNN cannot read pieces, letting the panel move out of the way before the next frame. Boundary scoring and one-cell candidate correction fix shifted board crops. Browser targets include Chrome, Firefox, Brave, Edge and Samsung Internet when optional app-switch pause is enabled. Full-width mobile candidates and prior-region reuse bound geometry work. Local HTML/CSS engine controls expose full strength or approximate 1320–3190 Elo, 0.1–5 second search caps, depth and reduced motion. Stockfish remains native C++; no Rust rewrite was performed.

### Classic and neon themes

Automatic recognition remains the default. If the panel reports a grid but uncertain pieces:

1. Start a fresh standard bot/practice game **before any moves**. Keep every piece in its original square.
2. Expand the floating panel and tap **Learn theme**. Confirm that this is an untouched starting position, then select White or Black at the bottom.
3. The panel minimizes; keep the full board still and uncovered. Two stable frames must satisfy starting occupancy before the session-only templates are accepted.
4. Expand again to see status and move text. Calibration is in memory only: relearn after restarting screen sharing or changing the piece artwork.

This fallback learns shapes and colors from the explicitly labelled starting board; it does not infer missing history or silently assume a position. Empty squares estimate texture noise; unknown shapes, occlusions, ambiguous reads and illegal continuations still pause suggestions. A visible theme selector changes only the control-panel palette, not the external chess app.

Real vendored classic and blue PNGs were read through Java geometry/preprocessing and the actual ONNX model with exact 64-square placements. Synthetic textured classic/neon calibration tests cover both orientations, legal movement and abstention. **The exact user-provided neon artwork and a physical Chess.com capture session remain unverified.** Android can revoke screen sharing or kill the service; the overlay cannot persist beyond those events.

Optional model regression test after `bash tools/test.sh`: `npm ci --prefix tests/js --ignore-scripts --no-audit --no-fund && node tests/js/recognition.cjs`. The workflow executes this test before building the APK.
