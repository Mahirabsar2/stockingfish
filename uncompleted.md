# Uncompleted Stockingfish work

Updated: 2026-12-01
Status terms: pending means still required; blocked means evidence/access is missing. No application requirement has been user-approved for deferral or removal.

## Setup follow-through

- Approved minimal setup checks passed; results are in `SETUP_REPORT.md` and `completed.md`.
- Preserve these records in the next reviewed commit and verify the final release archive from its exact committed revision.
- No new plugin/MCP installation is planned or approved. Skipped tools are not claimed fully vetted.

## P-400 application rebuild — pending

- Research/version/provenance: verify strongest compatible NCM-tracked Stockfish build, networks, actual UCI identity/options and licensing; determine native process/JNI integration.
- Native design approval: original board-first navigation/layout, adaptive icon, light/dark/AMOLED tokens, accessibility, responsive and recovery states. Existing hybrid stack choice is preserved.
- Traceable implementation/verification plan on `release/4.0.0`, with acceptance tests per P-400 section.
- Compose/Gradle build readiness; choose compatible pinned Android/Kotlin/Compose/Room/DataStore versions and prove the toolchain. Earlier Gradle native-platform startup failure remains unresolved.
- Exactly two primary modes, Move Finder and Deep Game Analysis, using two independent FULL Stockfish 19 engines with the same build/NNUE/full-strength policy, separate process/hash state, independent budgets, real stats, resource coordination, crash recovery and stale cancellation; remove Lite from the new runtime.
- Legal standard/Chess960/FEN/PGN/replay/undo/resynchronization, including all promotions/castling/en passant.
- Recognition geometry/calibration/themes/animations/per-square confidence, localized retry/recovery, unique legal reconstruction for obstructed boards and the reported indefinite uncertainty pause.
- User-bottom color, silent opponent observation and confirmed-current-user-only recommendations.
- Internal Deep Analysis before/after/best/opponent comparison, rating/platform/time-control availability, mover perspective, transparent Expected Points (EP) approximation, deterministic thresholds, evidence-backed special classifications/opening theory and full output.
- Opaque evaluation/current-next/EP/candidate/mate/stats surfaces, distinct scalable aligned highlights/arrows/threats/minimal mode and reduced motion; preserve approved classification palette/geometry unless the user changes it.
- Native TalkBack semantics, screen-reader announcements/deduplication/speed/verbosity/uncertainty; physical testing still required.
- Room games/analyses/migrations/backups, DataStore preferences/engine settings, structured local diagnostics and sanitized JSON exports/privacy controls.
- Rust only after a measured recognition/state/synchronization reliability or performance benefit; no additional language without justification.
- Full repeated automated/manual/device test matrix from `prompts.md`, record actual failures and fix release blockers.
- Successful GitHub Actions build/tests on the 4.0.0 branch, exact signed APK using existing certificate, separate source-only archive, installation/startup/integrity checks, test results and concise changelog.

## Evidence/access limits — blocked, not silently solved

- Complete chat transcripts are not exposed by available history tools; searches/snippets do not satisfy end-to-end-all-chats certification. No unsupported app-database extraction.
- Provider HTTP 403 prevented delegated audits/review; no independent reviewer ran.
- Exact supplied Classic/Deep Sea artwork and complete Chess.com theme fixture coverage require actual assets/screenshots, not generic palette substitutions.
- Physical device capture/endurance/rotation, Android compositor alignment, install/startup, TalkBack and low-memory behavior need a working device-testing route or user-assisted evidence. No phone control was used by setup.
- Universal theme support, arbitrary obstruction recovery and absolute maximum Elo cannot be guaranteed without evidence; fail closed and show uncertainty.

## Deferred by user

None. Setup-only decisions to skip optional integrations do not defer any Stockingfish 4.0.0 product requirement.
