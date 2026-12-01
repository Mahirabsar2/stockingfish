# Project context

Updated: 2026-12-01 | Branch: release/4.0.0 | Application baseline: 18f4170b6e062eea11c5e94b03de965b1198d9c8

## Goal right now
Approved minimal setup A–E is complete. Research and present Stockingfish 4.0.0's native application design, then obtain design/implementation-plan approval before application-code changes. No 4.0.0 APK exists yet.

## Architecture in 10 lines
1. Current app remains Gradle-less Java/D8/aapt2 with C++ Stockfish and ONNX Runtime.
2. Current runtime is FULL recommender plus Lite verifier; 4.0.0 must replace Lite with a second FULL instance.
3. Target: Kotlin/Compose primary UI, Canvas board, C++/JNI; legacy HTML not primary UI.
4. Rust requires measured performance/reliability benefit, not language count.
5. Confirmed-position synchronization, localized recognition recovery and stale-search rejection outrank polish.
6. Exactly two primary modes: Move Finder and Deep Game Analysis; Deep Analysis owns internal EP classification.
7. Two independent FULL processes use the same verified build/NNUE/full-strength policy, separate process/hash state.
8. Move Finder 0.5–2 seconds; independent longer Deep Analysis budget. No depth/node/NPS caps or fabricated statistics.
9. Runtime remains offline/local, accessible, with Room/DataStore and sanitized exports/migrations/backups.
10. Release gate: successful Actions build/tests, existing signing identity, exact matching signed APK and separate source-only archive.

## Decisions
- Setup project-local/no new spending; GitHub push/tag/verified release delegated; no force-push.
- Phase B closed: branch, backups, continuity and 18-note vault. Evidence: `docs/setup/PHASE_B_RESULTS.md`.
- User then selected “Approve minimal setup; existing tools, manual code map”. No new plugin/MCP/global changes.
- Minimal C–E complete: `INSTALL_LOG.md`, `SETUP_REPORT.md`, `knowledge/`, manual map and requested `prompts.md`, `uncompleted.md`, `completed.md`.
- Graphify is not installed. Manual map is explicitly lexical, not Graphify or a call graph.
- Skipped integration dispositions are not full source/install/security vetting. Existing global plugin metadata remains unchanged.

## Fresh evidence
- Combined setup/continuity/map/publication/record suite: 42/42 tests passed; separate smoke test passed.
- Vault lint: 18 notes/0 problems; map freshness passed; 26 nodes/349 lexical identifier references.
- Existing app regressions: 239 focused JVM assertions +151,319 pixel/memory assertions +12 Python tests passed.
- Three navigation questions verified against source; measurement JSON records 0.017163 seconds and 82,620 output bytes, not productivity/token savings.
- Official Compose semantics pilot hash: 863ab5240b113e22afd7305a893119d8da3afc03b590bf6fec30481c5fa8d332; 423,231 bytes. No Compose API build proved.
- Source-archive privacy/atomic-publication bugs reproduced and fixed narrowly; 12 publication tests passed. Host before-edit backup exists.
- Selected credential-marker scan checked 482 public text files, no selected matches; not a full security audit.
- Only `.gitignore` and `tools/source-archive.py` differ among previously tracked files; application code unchanged. Setup files uncommitted.

## Gotchas / failed attempts
- Prior delegation and two current read-only attempts failed provider HTTP 403. No independent review ran; do not retry unchanged or change providers.
- Direct Superpowers wrapper earlier exit 126; explicit Bash worked. No global chmod/repair.
- Earlier Gradle failed loading libnative-platform.so on Android aarch64; Compose readiness unresolved.
- Full 557-line master attachment was read previously; history tools expose excerpts, not whole transcripts.
- Initial navigation pilot assumed type references were calls; corrected by checking actual source definitions/callers.
- Source archive previously trusted .gitignore and overwrote output before validation; now path checks and same-directory atomic replacement are tested.
- Old Stockfish UCI docs URL returned 404. New official path: stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html.
- No privileged phone-control connection is currently ready; physical tests/install/launch must not be claimed.

## Next action and evidence
Read `prompts.md` for complete normalized P-400 scope and `uncompleted.md` for every pending product area. Read latest handoff and `SETUP_REPORT.md`.
Research strongest compatible NCM-tracked build, actual engine/network/options, Compose/JNI build readiness, legal Chess960/recognition recovery, transparent EP/classification, local storage and accessible native design. Present an original board-first design with explicit limits/approvals; preserve exact Classic/Deep Sea fixtures and approved classification palette. Then create/approve traceable implementation tasks and execute tests before claiming release readiness.

Refresh manual map at verified source milestones/session end with `python3 tools/code_map.py --write`, then `--check`. Continue keeping prompt coverage/evidence current.
