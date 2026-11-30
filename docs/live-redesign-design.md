# Stockingfish live tracking and interface redesign

## Intent
Make long sessions recover from transient recognition problems, keep the evaluation and move guidance visually steady and aligned, and replace the current app layout with a clearer professional chess-analysis interface. Preserve safe, on-device, opt-in use for permitted bot/practice sessions.

## Goals
- Consume the latest MediaProjection frames as they arrive; coalesce work to bounded inference rather than hiding the overlay on a polling timer. Android delivers discrete display frames, so this is event-driven live tracking, not continuous analog video or a promise of 60-fps inference.
- Keep the last confirmed FEN and rendered analysis during a short ambiguous interval, mark the session as temporarily uncertain, and never publish a stale move as current. Recover automatically when a legal position is observed; if history cannot be recovered safely, explain the next action without killing the scan service.
- Keep overlays persistent. Prevent the app's own rendered highlights/evaluation from corrupting recognition by using an explicit, testable capture/render strategy; do not trade away correct recognition to suppress flicker.
- Calibrate the capture-buffer-to-screen transform, including rotation/insets/scaling. Fit outlines to square boundaries and increase their high-contrast visual weight without obscuring piece artwork.
- Redesign the home/session, setup, engine, logs, and guide screens with a consistent chess-specific visual system. Preserve both existing board themes, legal controls, consent/safety copy, engine identity, accessibility, and offline-only behavior.
- Preserve Full Stockfish 19 recommendation plus independent Stockfish 19 Lite verification, current maximum-strength policy, time/depth controls, and separate signed-APK/source-archive release assets.

## Non-goals
- No unrestricted play assistance, network service, account access, screen/frame persistence, or fabricated board history.
- No Stockfish engine replacement, Rust rewrite, or unsupported claim of 60-fps vision.
- No claim of live-device Chess.com validation unless that workflow is actually exercised.

## Approaches considered
1. Targeted patch: quick fixes but leaves polling/state ownership and the current screen architecture intact.
2. Event-driven tracking and rendering redesign (selected): addresses the observed flash mechanism and uncertainty recovery at their owning layers while preserving the native/Java app and its existing engines.
3. Replace the entire capture and rendering stack: larger device-compatibility and regression risk without evidence the selected approach is insufficient.

## Design and constraints
- Keep screen capture on the existing foreground MediaProjection service. Use a latest-frame mailbox/coalescing scheduler and explicit lifecycle states; inference and engine work stay off the main thread and bounded. Reconcile frames against known legal history. Uncertainty may suppress a recommendation, but a single bad frame must not erase the last confirmed display or stop capture.
- Establish one coordinate transform from ImageReader dimensions to the overlay's screen coordinates; recalculate on display changes. Make overlay exclusion/reconstruction deterministic and cover the case where a detected move overlaps the previously highlighted squares. Maintain persistence without rapid visibility/alpha animation.
- Build presentation rules as pure/testable code where possible. Increase outline width/contrast with pixel/geometry assertions and avoid labels covering the board.
- Replace the current information hierarchy with a session-first dashboard and focused destinations for setup, engine controls, logs, and guide. Keep existing preferences and workflows compatible; retain theme and reduced-motion support.
- Keep current privacy boundaries and recognition abstention. Recovery can resume only on an unambiguous legal state; otherwise scan remains alive and shows a specific recovery instruction.

## Verification and delivery
Add regression tests for transient uncertainty/recovery, missed-move legal reconciliation, overlay contamination, coordinate transforms, stable rendering state, and UI contracts. Run all JVM/fixture/native-engine checks, build and verify the signed GitHub Actions APK and source-only ZIP, confirm the source revision and published assets. Distinguish automated checks from unverified physical-device workflows.
