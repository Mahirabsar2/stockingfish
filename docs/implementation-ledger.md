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
3.1.0 delivery completed in the subsequent session; see saved release verification records.

## 2026-11-30 — 3.2.0 classification and recognition
Plan: docs/superpowers/plans/2026-11-30-classification-recognition.md
Approvals: clarification/design ask-user prompts timed out. Proceeding with recommended focused fixes; these are not explicit user replies. Accessibility remains optional and disabled by default.
Review limitation: all three read-only delegates failed provider HTTP403. Continue direct investigation; no independent review claimed.
Evidence: palette mismatch; no glow and 0x30 fill in production; 1–2px real-artwork crop jitter causes abstention; UI_HIDDEN (20) incorrectly enters the >= RUNNING_LOW memory branch.
RED/GREEN: literal palette test failed on Excellent, then passed all ten exact colors. Added real shared raster and pixel/memory tests after missing-class failures. Single masked-square replay failed, now passes with bootstrap/multiple-mask/illegal-board rejection. Crop stabilization API failed compilation, then eight actual Neo/Neon cases plus 32 crop-jitter cases pass. Opaque/per-stamp-alpha APIs failed compilation; pixel tests now pass without fabricating opaque captured pixels.
Integration completed: Android now uses the shared raster, per-stamp alpha, optional trusted overlay, legal masked-square replay and categorical memory policy. No accessibility permission was enabled.
2026-12-01 resume: recovered current requirements and available chat excerpts; full transcript export unavailable. Read-only reviewer rejected by provider HTTP403; direct review only. Plugin SessionStart failure did not block the build and no plugin files were changed.
Theme scope: user reaffirmed Classic and Deep Sea. Exact tile files are not exposed to the runner; ask-user timed out to session learning for both, not explicit approval. Guide names both themes and requires fresh-start calibration/relearning. Do not conflate generic Neo/Neon or other online Deep Sea sprites with exact supplied artwork.
RED/GREEN: source contract was stale after drawing moved to ClassificationRaster; corrected it to inspect the shared production calls. Blue texture falsely entered pink-piece silhouette (75 false pixels); median empty-square texture subtraction now passes the new regression.
Verification: 239 focused JVM assertions plus151319 pixel/memory assertions,12 Python contracts,2 ONNX fixtures,18 actual-artwork/palette/orientation combinations,72 jitter and72 shared-raster overlay cases pass. Signed local3.2.0/30200 APK builds, resources align and v2/v3 certificate matches. Both extracted native engines pass14 integration assertions. Local APK SHA256 afeae55c8558fdd2d6eee8a272c603ea6e742d2107c12a778ffb6d65747a0a34.
Remaining release gate: commit/push focused files, successful GitHub Actions build, exact CI artifact download/source comparison, public tagged APK and source-only ZIP publication. Physical installation/live endurance/exact Deep Sea image tests remain unverified.

## 2026-12-02 — native 4.0.0 live integration continuation

Plan: `docs/superpowers/plans/2026-12-02-live-engine-continuation.md`.
Ruling: Continue saved changes inline; no subagents, global plugin repair, permission changes, license acceptance or new integrations. Existing original launcher artwork is preserved with an adaptive mask.
Review: Explicit seeded capture history, bounded recovered moves, analyst-owned played/candidate comparisons, Room live persistence and diagnostic confidence/telemetry are connected. The current Android compilation and device runtime are separate gates.
RED/GREEN: The local Move Finder lacked the selected-user-turn check. New native-wiring contract failed, then passed after adding `UciEngine.shouldGuide` before search; 10 native wiring contracts pass.
Verification: Core suites, 151,319 raster/memory assertions, 79 Python discovery tests, two ONNX fixtures, 18 theme/palette/orientation combinations, 72 crop-jitter and 72 overlay cases passed. Manual code map regenerated; freshness passes.
Local build: Gradle native integration and temporary-directory overrides reached SDK dependency validation, which rejected unaccepted licenses/incomplete packages. Do not silently accept licenses or claim local compilation. Use the existing Linux/NDK Actions route, then inspect actual compiler/Robolectric/signing results.
Open: The full prompt is not complete. Projective/unknown-position/bootstrap/universal-artwork/restart/endurance/TalkBack and other requirements remain documented in `uncompleted.md` and the coverage map.
