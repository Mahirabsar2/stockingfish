# Verification record

## 3.0.0-preview.3

- Resumed the uncommitted Preview 3 work after reading the requirements and delivery failures across the five prior Stockingfish chats. Independent delegates again failed with provider HTTP 403; no independent review is claimed.
- Deterministic JVM suites: 35 core, 29 UI, 31 synthetic theme/grid and 39 analysis/highlight/log assertions. Ten Python source/release contracts. All pass locally.
- Real native ARM64 Stockfish identifies as Stockfish 19 Lite, loads the embedded hash-verified Lite NNUE, returns legal moves for both sides through a persistent process, accepts 1320 Elo / 100 ms settings and returns to full strength. Four actual native searches pass.
- Actual classic/blue PNGs through Java geometry/preprocessing and the ONNX model pass exact 64-square placements (minimum confidence 0.922/0.906).
- Real Neo/Neon artwork, rendered on green/purple palettes in both orientations, passes eight supervised-calibration cases and exact 64-square placements after e2e4/e7e5/g1f3. Minimum confidence 0.827–1.000. This is artwork-composite testing, not screenshots from the user's phone.
- The real-theme test first failed downloading the display name `neo`; the stored artwork identifier is `ejgfv`. Correcting the test then exposed a genuine geometry defect: the fast path stopped at y=130 instead of y=137. Wider coarse refinement followed by pixel refinement fixes the reproduced boundary error without weakening confidence or occupancy checks. The regression asserts boundary alignment and moved-piece positions.
- Artwork downloads stay under ignored build/research only; proprietary piece images are not added to the APK or source ZIP. Both real-theme tests run in CI.
- API 35 compilation, dex generation and stored/aligned resources.arsc passed before final signing. Final signature/ZIP checks and publication are gated by tools and CI, not asserted from these source notes.
- Source highlight squares are outline-only; destination squares use a matching translucent fill. Palette mapping and orientation/fractional coordinate tests pass. Grades are local heuristics, not Chess.com Game Review.
- The old SF bubble/panel is removed. A non-touchable highlight/evaluation layer and notification controls replace it. Highlights are briefly cleared for clean capture (80 ms minimum, 500 ms timeout); zero flashing is not claimed. The app cannot exclude its own overlay from whole-screen MediaProjection.
- Logs persist at most 300 events / 48 KiB of move/error metadata privately on-device. No screen frames, screen text or uploads. Theme templates stay in memory only.
- Native installation, actual overlay pixel alignment, highlight flicker, TalkBack, large-font behavior and full live Chess.com capture remain unverified because no privileged phone runner is connected. Do not treat fixture success as universal theme support or disable Play Protect.


## Historical 3.0.0-preview.2 verification

- JVM suite: 35 core assertions, 29 UI/control assertions, 31 theme/grid assertions. Nine source/release contract tests pass.
- New calibration tests were first observed failing because `ThemeTemplates` was missing. They pass after implementation. A stronger blue texture fixture then reproduced a learning rejection; estimating texture noise from empty starting squares fixed it.
- A grid-alignment regression first failed with a 3 px displaced crop. Boundary scoring now returns the actual square boundaries. Real PNG/model tests exposed one-cell-shifted candidates; candidate correction and geometry filtering removed the contested false reads.
- Actual `chesscom-italian-white.png` and `pale-blue-tds-board.png` vendored PNGs pass exact 64-square expected placement using Java geometry/FrameTiles and the real ONNX model through its WASM backend at the app's 1000 px processing limit. Minimum per-square confidences were 0.922 and 0.906 on this run. This is not an Android JNI or live projection test.
- The native Android APK compiles, resources are stored/aligned, and APK Signature Scheme v2/v3 verify using the existing release certificate. See release assets/checksums for the final build.
- Browser DOM interactions verified Elo presets, 0.1 s/5 s quick selections, palette and reduced-motion controls. `browser_eval` was correctly blocked by the page's restrictive CSP. A visual screenshot was unavailable because Harness was not in the foreground; no visual or installed-WebView acceptance claim is made.
- Capture no longer hides the panel to sample frames. Geometry remains available when piece classification abstains, so a covering panel can move clear before the next read. The reader can acquire queued buffers on a timer and reuse a static image for temporal stability instead of requiring changes in a static projection. These lifecycle paths are compiled and structurally checked, not exercised on an installed app.
- Explicit calibration confirmation labels an untouched starting board and orientation. Samples stay in memory for the capture session. Unknown art/occlusion and legal-history ambiguity abstain. Synthetic tests are not proof that the exact neon artwork shown in chat works.
- Independent review was attempted twice; both delegated requests were rejected with HTTP 403. Direct review and tests were used instead. No independent review approval is claimed.

Final GitHub Actions result and hashes are recorded in the release. Real installation, full screen-share workflow, accessibility interaction, live rotation/cancellation, TalkBack/font-scale behavior, exact user-supplied neon artwork and Play Protect acceptance remain unverified. No Rust rewrite or universal detector compatibility is claimed.

## Historical record: 3.0.0-preview.1

## Executed on the Android build host

- Java21, D8 9.2.4-dev, Android aapt2 and API35 android.jar execute successfully.
- Existing core suite: PASS35 assertions; perft20/400/8902, legal move/FEN tracking, recognition confidence/stability, stale session rejection and White-perspective UCI score parsing.
- New UI-state suite: PASS20 assertions. Tests were observed failing for the missing UiState class before implementation; readiness/consent, limits, move labels and confidence labels now pass.
- Source release contract: PASS5 tests. Initial failures exposed missing version metadata and UI/build files before implementation; final resource/build/privacy/corresponding-source checks pass.
- Full native Java activity/overlay compilation against API35 succeeds. aapt2 links resources and D8 generates executable dex.
- Official ONNX Runtime Android1.22.0 AAR SHA256 verified as 04a4617a9c797cf49225595e45b5546081cb34c86ac817581141577d3b7dbfe2. Java and ARM64 JNI are from the same official artifact.
- Unsigned APK built successfully; resources.arsc is stored and 4-byte aligned after dex/native additions.
- Actual Android Stockfish engine executed from host exec-capable scratch. The UciEngine wrapper verified Stockfish19 identity, loaded embedded NNUE, performed two consecutive legal searches with one persistent process, and parsed scores for both sides. The fixed test position is not a recognized live game.
- Release signing key generated privately outside the checkout. No key or password enters source, artifacts or CI.

## GitHub build and final release checks

The GitHub workflow rebuilds Stockfish from the vendored exact source and NNUE using an Android NDK, runs JVM/source and actual-model/artwork tests, compiles the Android app, signs with the existing encrypted repository secrets, checks APK/source ZIP contents and uploads two separate artifacts: signed APK only and source ZIP only. See the associated GitHub Actions run and release notes for the actual final run status, certificate fingerprint, final SHA256 values and download checks.

The source ZIP is created from the committed Git tree and includes SOURCE_REVISION.txt. Tests reject APKs, keys, native binaries, bytecode, runtime files and dependency caches in that archive. The complete app, resources, model, engine source/NNUE and vendored Fenshot sources remain included.

## Not executed; no claim made

No privileged phone runner was connected. The rebuilt application has not been installed or launched on this device by the agent. Real Android UI screenshots, TalkBack navigation, large-font behavior, screen-capture permission cancellation/rotation under a live session, representative multi-theme recognition accuracy and a complete Chess.com bot-game workflow are unverified. Native controls and safe insets were implemented, but compilation/static tests do not prove these device behaviors.

No Play certification or Play Protect acceptance is claimed. Do not disable Play Protect. Treat this as a development Preview, not a universally compatible or release-validated chess assistant.

## Review availability

Two independent read-only subagents were dispatched; the provider rejected both with HTTP403 client_not_allowed. Their audit/review results were unavailable. The implementation was reviewed directly and checked with compilation, deterministic tests and release validation. This is not an independent code-review approval.
