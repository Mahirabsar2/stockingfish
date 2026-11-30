# Live tracking and interface implementation plan

> Execute inline in the existing isolated `.worktrees/chess-club` release worktree. Do not alter root `main`. The two attempted read-only subagents failed with HTTP 403; use local review, not assumed independent review.

## Ownership and architecture

- `OverlayService.java`: MediaProjection lifecycle, latest-image mailbox and bounded event-driven inference; main-thread publication only. Drain ImageReader even during recognition. No periodic overlay visibility changes.
- `OverlayViews.java`: persistent overlay rendering and immutable capture-compensation snapshots. Draw square-aligned high-contrast borders and a steady evaluation bar; retain a labelled previous evaluation while the next move is verified.
- New pure `OverlayCompositor.java`: identify a known overlay paint stamp using its opaque stroke fingerprint and invert only the app's known alpha blend. Never replace board squares with historic pixels or invent pieces. Reject unavailable/ambiguous compensation and retain confidence abstention. Keep recent paint stamps to cover compositor timing around an analysis update.
- New pure `LiveDisplayState.java`: bounded retention after a transient bad read, explicit invalidation for lifecycle/privacy changes, and separate current-result/previous-evaluation validity.
- `BoardRecognizer.java` / `BoardGeometry.java`: classify compensated images, preserve per-axis resize transforms, refine grid boundaries against source-resolution pixels before publication.
- `GameTracker.java`: bounded, uniquely legal recovery up to four plies from a known state; refuse ambiguous/truncated searches. Confidence rejection must happen before expensive recovery. Tracker work stays off the main thread.
- `MainActivity.java`, `UiKit.java`, `assets/ui/engine.html`: redesign all destinations, session-first information hierarchy, compact engine/recognition status, consistent sans-serif typography, restrained cyan/green accents, clear errors and actionable recovery. Preserve consent, offline control bridge, both board themes, engine roles/time/depth, notification controls, logs and guide.
- `tests/LiveTrackingTests.java`, existing JVM/Python/JS tests: regression evidence, not only source-string contracts.
- Manifest/build/workflow/docs: version `3.1.0`, version code `30100`, matching APK/source filenames and current verification limits.

## Task 1 — Prove failure mechanisms
1. Run the existing JVM/Python battery as a baseline.
2. Add failing tests for four-ply recovery, ambiguity/budget refusal, overlay alpha reconstruction, alignment transforms and transient display retention.
3. Update structural tests to require persistent overlay behavior instead of explicitly requiring the known flash-causing `setVisibility(cleanCapture...)` implementation.
4. Verify tests fail for missing/new behavior before production edits.

## Task 2 — Tracking and geometry
1. Implement bounded legal recovery with no hidden-state guessing; test normal moves, captures, both orientations, new game, low confidence, and missed three/four plies.
2. Add explicit viewport transforms and source-resolution boundary refinement. Test non-integer scaling, nonzero origin, rotation and rounded frame sizes.
3. Separate soft uncertainty from hard invalidation. Preserve analysis work/FEN on one bad read; clear stale move guidance once a changed position is actually observed or grace expires. Keep the previous evaluation visibly labelled during bounded reacquisition.
4. Run focused tests and the full JVM battery.

## Task 3 — Persistent live capture
1. Extract immutable overlay paint snapshots produced by the same renderer as the visible overlay; use `.79` global window alpha to preserve touch-through on Android 12+.
2. Implement and test fingerprinted alpha reconstruction for captured app pixels, including source border, destination fill, alternate move stamps and no-overlay frames. Restore actual current-frame pixels mathematically, never reuse a prior board image.
3. Replace the 650 ms hide/capture/restore loop with a continuously drained ImageReader and latest-image mailbox. Coalesce recognition to a bounded cadence, keep at most one pending image, close all acquired images, handle idle static boards without buffer deadlock, reset on resize/consent/epoch changes.
4. Keep tracking and expensive work on the vision worker. Verify no scan-driven `INVISIBLE`, `GONE`, alpha animation or engine cancellation remains.

## Task 4 — Complete UI redesign
1. Replace current green/serif-heavy screen styling with a cohesive dark chess-analysis cockpit: clear hierarchy, session status first, compact navigation and consistent spacing/touch targets.
2. Rebuild Home, Setup, Engine, Logs and Guide content/layout; retain all existing functions, permissions and safety disclosures.
3. Restyle offline engine controls and make WebView height content-driven rather than a fixed 1100 dp blank scroll region. Keep every control wired to its current preference.
4. Build a localhost preview for the HTML controls; verify controls, 320/360 px layout and browser console. Do not claim a browser view validates native Android layouts.

## Task 5 — Release verification
1. Update version/filenames to `3.1.0` / `30100`, add regression/verification documentation, preserve third-party licenses and release signing secrets. This task is now implemented locally; remaining steps are CI and publication gates.
2. Run `bash tools/test.sh`, actual ONNX classic/blue fixtures and Neo/Neon/orientation fixtures, dual-engine native integration tests, and actual Android compilation. Review the entire diff for regressions and privacy leaks.
3. Commit/push only intended release files to `Mahirabsar2/stockingfish`, wait for the exact GitHub Actions revision to succeed.
4. Download the actual CI APK and separate source ZIP. Verify APK signature/certificate, source revision/exclusions, archive integrity, both extracted engine identities and independent verification tests.
5. Publish `v3.1.0` with the two exact CI assets; verify public release/download metadata and asset checksums. Deliver direct APK and source links. Explicitly disclose any unperformed physical-device/live-game test; never promise a bug-free build.
