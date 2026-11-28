# Stockingfish: Chess Club redesign and first source release

## Intent
Finish the existing native Android application, replace its entire setup and overlay UI, and publish a signed APK plus a separate APK-free source archive at https://github.com/Mahirabsar2/stockingfish. Continue future updates in that repository.

## Selected approach
The user selected **Chess club**: ink-dark surfaces, warm ivory typography, sage accents, a board-led home, and separate Setup, Engine and Guide destinations. Technical studio (cyan, dense diagnostics) and light editorial (ivory, forest green) were considered but not selected.

Keep the existing Java/View architecture rather than migrate to Compose or embed a website. This preserves the offline engine, avoids a new framework/toolchain and keeps this release achievable on the phone. The frontend-design and UI/UX Pro Max skills inform the visual system; they are not app runtime dependencies. UI/UX Pro Max's generic landing-page/testimonial result was rejected as irrelevant to this native utility; its Android 48dp target and 4.5:1 contrast guidance applies.

## Product and constraints
- Offline standard-chess analysis for permitted bot/practice use only. No network permission, accounts, analytics, automatic moves, manual FEN editor or file-storage permission.
- Preserve explicit Practice Mode consent and fresh Android screen-share approval. Accessibility remains optional, package-metadata-only app-switch pausing.
- Preserve legal-move/FEN tracking, stable recognition, uncertainty abstention, evaluation from White's perspective, depth and time settings, and independent engine self-test.
- Native Java, minimum Android 8/API 26, target/compile API 35; ARM64-only initial distribution. Package remains dev.stockingfish.rebuild.
- Recognition compatibility and real-device Chess.com end-to-end validation are not established. Clearly label the release Preview, never fabricate a detected board or successful live test.

## Visual system
- Ink #101612, surface #19211B, raised #222D25, border #354338, ivory #F3F0E7, sage #B9D59B, muted #ADB9AA, warning #E5BD84, danger #F0AD9D.
- Serif display headings and a geometric knight/board mark evoke a chess club; native sans-serif body and monospaced numeric labels keep controls legible. No remote fonts or decorative emoji.
- 8dp spacing rhythm, 20–24dp page gutters, modest 16–22dp corner radii, visible separators, native ripple/focus treatment, minimum 48dp controls. Body copy normally 14–16sp. No glow, gradients, flashing or forced animations.
- Bottom navigation: Home, Setup, Engine, Guide. Scrollable content and bottom/system insets; controls and copy wrap instead of assuming fixed text widths.

## Screens and interaction
### Home
Identity header and Preview label; large serif “A clearer next move.” heading; explicit illustrative board artwork, not a live detection; session state, Practice Mode switch, primary Start screen scan button (Stop capture while active), and route to Setup. Privacy and preview caveats stay visible without dominating the screen. No invented live score or confidence.

### Setup
Individually actionable overlay and notification permissions with real granted/not-granted states; optional app-switch safeguard with plain-language disclosure before opening Android settings; local-processing privacy explanation and ordered first-run steps. Screen sharing is requested only after explicit Start and disclosure.

### Engine
Stockfish 19 identity, labeled native sliders for depth 4–20 and thinking time 150–3000ms. Preserve one engine thread, 16MiB hash and bounded inference. Independent local self-test displays real pass/failure and identifies its fixed test position; no fake diagnostics. Worker lifetime is owned by the activity.

### Guide
Fresh standard bot-game requirement, overlay controls, uncertainty recovery, privacy, installation warnings and dependency/license information. Never advise disabling Play Protect.

### Floating overlay and arrows
Replace neon canvas UI with a quiet sage/ivory panel, legible status and recommendation, explicit White-perspective evaluation and recognition confidence, and clear drag/resize/minimize/opacity affordances. Prefer real native buttons for touch and accessibility over tiny painted hit areas. Keep the arrow layer non-touchable. A move/evaluation appears only when current, opted-in and confirmed; hide on uncertainty. Collapsed chip remains draggable and expandable.

## Implementation and release structure
Work in an isolated Git worktree based on the existing GitHub main (currently just README), preserving the separate local historical snapshot. Publish actual app sources, resources, tests, build scripts, legal notices, exact Stockfish source/NNUE, model assets and required native dependencies. Exclude old APK/decompilation build output, node_modules, tarball duplicates, private signing material and .harness runtime data. Document build inputs and provenance.

Provide reproducible dependency acquisition and a GitHub Actions build/verification workflow. Build with Java/aapt2/D8 on this phone; verify package metadata, signatures, archive exclusions and checksums. A new release signing key lives only in the app-private home, not GitHub or archives. Public fingerprint and checksum files identify the APK. Signed APK and source archive are separate GitHub Release assets.

## Acceptance checks
1. Existing 35 core assertions/perft remain passing; add focused tests for UI state/limits and release contents before implementation.
2. Every native source compiles against android-35; aapt2 links all resources; D8 produces dex; APK signature verification succeeds.
3. Validate manifest privacy, required native libraries, model, embedded engine and version; source archive contains source and no APKs/keys/runtime output.
4. Run a real engine UCI/NNUE search on this device. Do not equate this with installation or screen-recognition testing.
5. Push source to the requested repository and verify downloadable APK/source assets and their checksums.
6. If privileged phone access remains unavailable, report installation/UI/live capture checks as not run rather than claim them.

## Builder decisions
Exact component factoring, icon paths, board illustration, test tooling and small layout details are implementation decisions within these constraints. No extra product features, onboarding wizard, network service or framework migration.
