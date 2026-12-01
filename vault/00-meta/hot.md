---
type: meta
status: active
created: 2026-12-01
updated: 2026-12-01
tags: []
source: "CLAUDE.md; SETUP_SPEC.md; .claude/context.md"
---
# Hot (read first, keep under ~500 words)

## Current priorities
- Approved minimal setup A–E is complete with 42/42 setup tests, 18-note/0-problem lint and existing regressions passing. Next: research and approve the native application design; app implementation remains paused.
- Preserve release history on `release/4.0.0`; older workspace-root `main` is not the application worktree.
- Read [[Project baseline and native target]], [[Setup approval boundaries]] and [[Setup verification and recovery]] before changes.

## Recent decisions
- Target: Kotlin/Compose primary UI, Canvas board and C++ Stockfish; Rust only with measured benefit. See [[Hybrid native and dual full engines]].
- Exactly two independent FULL Stockfish 19 instances, the same build/NNUE/full-strength policy, no Lite or third classifier. Deep Analysis owns EP-based classification.
- Move Finder uses 0.5–2 seconds; Deep Analysis has a separate configurable longer budget. No fabricated ratings, strength or statistics.
- Confirmed-position synchronization, localized recovery and user-side-only guidance outrank visual polish. See [[Recognition trust and stale guidance]].
- Minimal C–E used existing integrations and the approved labelled manual map. No new plugins, MCP servers, global settings or application code changed; source-archive privacy was fixed and tested.

## Open questions
- Full history exports are unavailable; recovered excerpts and notes are not complete transcripts.
- NCM provenance, Compose readiness, justified Rust scope, exact artwork and physical testing need application-specific evidence. See [[Host and application evidence limits]].
- Graphify is not installed; approved manual map is `docs/setup/MANUAL_CODE_MAP.md`. Refresh/check with `tools/code_map.py` at milestones.
- `prompts.md`, `uncompleted.md` and `completed.md` now exist at the approved final setup stage. Read them for full pending requirements and actual evidence.
- Navigation: [[Architecture MOC]], [[Decisions (ADRs) MOC]], [[Modules MOC]], [[Runbooks MOC]], [[Research MOC]], [[Changelog MOC]].
