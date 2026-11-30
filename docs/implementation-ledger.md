# Implementation ledger
Plan: docs/superpowers/plans/2026-11-28-chess-club-redesign.md
2026-11-28: Baseline core tests pass (35 assertions); Java21, D8, aapt2 and API35 verified.
Ruling: Subagents rejected by provider HTTP403; implementation and final review run directly.
Ruling: Isolated release branch begins at origin/main, preserving GitHub history; old local snapshot remains untouched.
Ruling: Generic landing-page UI/UX retrieval rejected; native Android touch-target/contrast guidance retained.
Task 2 partial: UiState added after expected missing-class test failure; 20 UI assertions now pass. Native activity, shared tokens and static board artwork implemented; compile/package checks remain pending.
Task 2: Android API35 javac/aapt2 compile succeeded. Native UI and floating panel implemented; 55 JVM assertions pass.
Task 3: Official ONNX1.22 AAR fetched and hash verified; unsigned APK built; aligned resources.arsc verified.

## 2026-11-30 — 3.1.0 live tracking release
Plan: docs/superpowers/plans/2026-11-30-live-tracking-redesign.md
Ruling: Resume the existing design and in-progress implementation; preserve both maximum-strength native engines and the source-only delivery contract. Root main remains unchanged.
Review: A read-only delegate failed with provider HTTP 403; continue direct review, without claiming independent review. No plugin changes were required after the SessionStart hook permission error.
Fix: Reproduced `old evaluation expires`; corrected the exclusive 10-second boundary and wired the actual service to the tested expiry gate. Added ambiguity, missing-frame and nonfinite-confidence coverage.
Verification: 212 JVM assertions and 12 Python contracts pass. Two actual ONNX board fixtures, eight Neo/Neon orientation/palette fixtures and 32 persistent-overlay/current-piece cases pass.
Build: Local signed 3.1.0 / 30100 APK compiled and passed v2/v3 signing and resource alignment. Both engines extracted from it pass all 14 native integration assertions. Device installation/live-game endurance remain unverified.
Pending: Download and verify the exact source CI artifact (long download ongoing), attach both verified CI assets to the draft v3.1.0 release, publish, verify public direct-download hashes, record results.
