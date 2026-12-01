---
type: module
status: active
created: 2026-12-01
updated: 2026-12-01
tags: [architecture/baseline]
source: "README.md; CLAUDE.md; .claude/context.md; tools/test.sh"
---
# Project baseline and native target

## Observed baseline

The release worktree is `.worktrees/chess-club`, now on `release/4.0.0` at application baseline `18f4170b6e062eea11c5e94b03de965b1198d9c8`. Older workspace-root `main` is not the release project. Existing app code is Java with a Gradle-less Java/D8/aapt2 build, ONNX recognition and native C++ Stockfish. The 3.2.0 FULL recommender and Lite verifier do not meet the two-FULL requirement.

## Requested target, not an implemented result

Kotlin/Compose primary surfaces, a custom Canvas board, C++ Stockfish through JNI, two independent FULL engine processes, Room, DataStore and sanitized local diagnostics. A bounded Rust module needs measured performance or reliability benefit. Legacy HTML is not the primary UI in the target design.

Exactly two primary modes remain Move Finder and Deep Game Analysis. Deep Analysis owns classification using its own engine comparisons and Expected Points calculations, not a third engine or an independent AI model.

## Evidence boundary

Baseline regression checks do not prove a Compose build, Chess960 support, all-theme recognition or physical TalkBack operation. No 4.0.0 application implementation is authorized by Phase B.

Related: [[Architecture MOC]], [[Hybrid native and dual full engines]], [[Recognition trust and stale guidance]], [[Host and application evidence limits]].
