# Uncompleted Stockingfish 4.0.0 work

Updated: December 2, 2026. The user has not approved removal or deferral of any product requirement. A verification APK is not a feature-complete final release. The detailed requirement-by-requirement status is in `docs/coverage-4.0.0.md`; executed evidence is in `docs/verification-4.0.0.md`.

## Required implementation still open

- Recognition: projective perspective/homography correction, reliable partially cropped and obstructed board support beyond uniquely recoverable masked squares, complete board/piece-theme coverage and automatic live Chess960 bootstrap. Exact supplied Classic and Deep Sea artwork is not available as exposed files; generic fixtures do not certify those assets.
- Live tracking: dedicated premove handling, automatic unknown-position/Chess960 bootstrap and physical full-game/restart/endurance validation remain open. Deep Game Analysis live classification is wired through the independent analyst, but Android/device durability remains unverified. Explicit FEN/PGN/Chess960 seeding, live played-move persistence and second-engine candidate classification are now wired and pass focused pure-core/source contracts, but still require the current Android build and capture-device checks. Move Finder remains fail-closed on uncertain or outdated positions.
- Tactical explanations and special classifications: broad known-position validation of sacrifices, threats and defensive resources. Great currently compares analyzed MultiPV alternatives, not every legal alternative; do not claim mathematical uniqueness or exact Chess.com parity. Expected Points rating calibration remains approximate and unvalidated. Automatic on-screen rating/platform/time-control extraction is missing; absent ratings are not invented.
- Highlighting: distinct tactical-purpose styles and overlapping-arrow arbitration beyond the current recommendation/classification layers; actual hardware alignment and opacity remain unverified.
- Accessibility: meaningful evaluation-change speech, full verbosity behavior and physical TalkBack, large-font and small-square interaction checks.
- Native Room/DataStore integration: saved-game/report library browsing/restoration remains incomplete. Structured confidence and sanitized JSON diagnostics have focused tests, but real capture/restart/endurance verification is still required.
- Rust: no measured comparative performance/reliability benefit has been established and no Rust module has been implemented. Do not pretend that a benchmark proved it unnecessary. Keep Kotlin/Java integration and the existing C++ engine; add another toolchain only for a clear measured reason.

## Required verification and delivery still open for the current working revision

- Android compilation/Robolectric tests remain pending for the latest source. Fresh local core regression, 79 Python tests, two real ONNX fixtures, 18 artwork/palette/orientation combinations, 72 crop-jitter cases, 72 overlay cases and map freshness passed. Local Gradle reached Android SDK loading but is blocked by unaccepted SDK licenses/incomplete SDK packages; existing GitHub Actions is the approved build route. No license was accepted silently.
- Build and verify the latest signed APK and separate matching source-only archive from the exact committed `release/4.0.0` revision. The previous `cff73cf` artifacts passed integrity checks and 16 actual packaged JNI/engine assertions, but do not contain later adaptive-budget/confidence, live-session or current-turn guard changes.
- Publish the verified APK/source with explicit prerelease status and accurate changelog; verify public asset digests and real download responses. Do not substitute an older APK for the new source.
- Confirm both independent FULL Stockfish 19 development-successor processes use the same pinned build/NNUE/full-strength settings, separate hash state and independent live/deep budgets in the final packaged artifact.
- Physical installation/startup, capture-consent workflow, live full-game synchronization, engine recovery under real device pressure, low-memory devices, responsiveness, orientation changes, compositor alignment and TalkBack remain unexecuted. No ready authorized privileged/device-owner testing route is available.

## Evidence and history limits

- Complete earlier chat transcripts are not exposed by the available history tools. Searches, snippets and saved project records are useful continuity evidence, not proof of end-to-end reading of every chat.
- No subagents are permitted. Earlier delegated provider HTTP 403 failures are not successful audits or independent review.
- The Superpowers SessionStart wrapper exit 126 does not prevent direct skill/tool use. No global plugin repair, permission change or new integration was performed.
- No universal synchronization, arbitrary obstruction recovery, absolute maximum strength/throughput or zero-bug guarantee can be certified from these tests.

## Deferred by user

None. Every missing, partial or unverified requirement remains open.
