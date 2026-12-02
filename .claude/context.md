# Project context

Updated: December 1, 2026 | Branch: release/4.0.0 | Original release baseline: 18f4170b6e062eea11c5e94b03de965b1198d9c8

## Goal right now

Continue the existing 4.0.0 native rebuild inline, without subagents, through verified signed APK/source delivery. The user explicitly requested continuation, not another setup interview. Phase B and approved minimal C–E setup are historical completed work. Root `main` is an older project, not the active application.

## Current architecture

1. Kotlin/Compose primary activity (`NativeActivity.kt`) with a Canvas chessboard and native square semantics. Legacy HTML is not the launcher.
2. Pure Java standard/Chess960 rules, FEN, SAN, PGN, replay, undo and bounded legal observation recovery.
3. Exactly two independent FULL engine processes through JNI: Move Finder and Deep Game Analysis. No Lite runtime or third classifier engine.
4. Actual pinned UCI identity: `Stockfish dev-20261130-39a2bc72`, a full Stockfish 19 development successor. One embedded `nn-684d0e60e71d.nnue` is used by both processes.
5. Full-strength settings: Skill 20, LimitStrength false, Ponder off; separate hashes, memory-safety allocation and serialized compute. No depth/node/NPS limits.
6. Live budget is 500–2000 ms; new `LiveSearchBudget` selects time from board complexity under the user ceiling. Deep analysis keeps its independent longer setting.
7. DeepAnalysis owns before/actual/best searches, mover normalization, approximate rating-aware Expected Points and internal classifications. Proprietary Chess.com parity is not claimed.
8. Existing capture/ONNX/theme/compositor integration rejects uncertain and stale positions. Projective recognition and full live Chess960 bootstrap are still missing.
9. Room games/reports and DataStore settings have compiled and passed storage tests. A full saved-game/report library remains incomplete.
10. New confidence snapshots/structured diagnostic export retain observed per-square values, nulls for unavailable/masked squares and actual engine measurements without screenshots/account names/raw error messages.

## Authoritative evidence

- Successful prior CI: run `46707644622`, revision `cff73cf1cb8cf7bc1b5c2e0ef4c86f1d32d07b0c`. Native Compose release, eight storage tests, signing and separate APK/source uploads passed.
- Root `dist/ci-46707644622/verification/VERIFIED.json`: exact downloaded package 4.0.0/40000, API26/target35, nondebuggable, v2/v3 existing certificate, aligned resources, actual embedded NNUE, 719 source files matched byte-for-byte, no private/generated archive entries.
- Prior artifact APK SHA-256: `083e59d9588fdea238c1bac3a8986735adb0b3254f4c21f66b22c3dda5bfa8dd`; source SHA-256: `4587cf3c7b513bd1790a10f05c66696e9f3a3aaca75c1077f2a940b381586330`.
- Actual libraries extracted from that APK passed 16 real FULL-engine/JNI assertions on this phone's JDK, including dual identity/MultiPV, deep ownership, cancellation/recovery and Chess960.
- New local regression log `build/resume-21-green.log` passed core/rules/EP/UCI/tracking/rendering, 969 adaptive-budget assertions, confidence diagnostics and release/source contracts. Later tests/edits require a fresh final run.
- Initial artifact check rejected modern aapt2's `minSdkVersion` label; focused tests reproduced missing compatibility, then both label forms and wrong-version/debug/permission rejection passed. Initial README legacy wording failure was fixed truthfully.
- New masked-theme confidence tests exposed missing individual values and aggregate inflation from unobserved squares; confidence arrays and measured-only means corrected this. A mate-telemetry regression also failed before the fix: JSON now separates mate from centipawn scores.

## Limits and safety

- No independent reviewer ran; provider HTTP 403 made previous subagents unusable and the user prohibits all further delegation.
- SessionStart wrapper exit 126 is a plugin execution problem; direct skills/tools work. No global repair or chmod was performed.
- Shizuku is not installed; no privileged/device-owner phone-testing route is ready. Linux/JDK/SDK tools work, but installed APK startup/capture/TalkBack/low-memory/rotation are unverified.
- Complete chat transcripts are unavailable; available Stockingfish excerpts and saved records were recovered without an end-to-end-reading claim.
- Exact user Classic/Deep Sea artwork files are not available. Rust comparative benefit is unmeasured, not disproved.
- No feature removal/deferral was approved. `uncompleted.md` and `docs/coverage-4.0.0.md` preserve remaining requirements. Never certify zero bugs or call a verification APK fully complete.

## Next action

Finish review and fresh tests of the current adaptive-budget/confidence/diagnostic changes, update the manual map and requirement coverage, commit reviewed source and notes, push release/4.0.0, then wait for its exact successful Actions build. Download/verify the final APK/source, run the packaged JNI tests and publish an explicitly labelled verification prerelease with real public download links. Never deliver the old cff73cf APK as though it contains the new changes.
