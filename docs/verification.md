# Verification record: 3.0.0-preview.1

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

The GitHub workflow rebuilds Stockfish from the vendored exact source and NNUE using an Android NDK, runs JVM/source contract tests, compiles the Android app, checks APK/source ZIP contents and uploads an unsigned APK plus source archive. The exact Actions APK is downloaded and signed privately off-runner before publication. See the associated GitHub Actions run and release notes for the actual final run status, certificate fingerprint, final SHA256 values and download checks.

The source ZIP is created from the committed Git tree and includes SOURCE_REVISION.txt. Tests reject APKs, keys, native binaries, bytecode, runtime files and dependency caches in that archive. The complete app, resources, model, engine source/NNUE and vendored Fenshot sources remain included.

## Not executed; no claim made

No privileged phone runner was connected. The rebuilt application has not been installed or launched on this device by the agent. Real Android UI screenshots, TalkBack navigation, large-font behavior, screen-capture permission cancellation/rotation under a live session, representative multi-theme recognition accuracy and a complete Chess.com bot-game workflow are unverified. Native controls and safe insets were implemented, but compilation/static tests do not prove these device behaviors.

No Play certification or Play Protect acceptance is claimed. Do not disable Play Protect. Treat this as a development Preview, not a universally compatible or release-validated chess assistant.

## Review availability

Two independent read-only subagents were dispatched; the provider rejected both with HTTP403 client_not_allowed. Their audit/review results were unavailable. The implementation was reviewed directly and checked with compilation, deterministic tests and release validation. This is not an independent code-review approval.
