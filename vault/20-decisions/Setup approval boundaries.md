---
type: decision
status: active
created: 2026-12-01
updated: 2026-12-01
tags: [setup/scope]
source: "SETUP_SPEC.md; docs/setup/CANDIDATE_AUDIT.md; .claude/handoffs/2026-12-01-phase-b.md"
---
# Setup approval boundaries

## Decision

Keep setup project-local, reversible and free of new spending. Preserve history. Phase A inspection and Phase B branch/backups/continuity/vault were approved. Phase B does not authorize plugin/MCP installation, global settings, hook repairs or application-code changes.

## Consequences

- AndroidHarness may import compatible Claude-format plugins; a missing `claude` executable does not invalidate every plugin. Inspect each component and runtime separately.
- Portable `.claude/commands/` files are manual procedures, not registered host commands or proved hooks.
- Graphify is not installed. Installation needs concrete source/scope/rollback approval. Do not claim a refresh without an actual tool or labelled manual map.
- Project notes and prompts may ship after sensitive-data exclusion. Credentials, signing material, private settings, backups and unsanitized diagnostics may not.
- Create `prompts.md`, `uncompleted.md` and `completed.md` after approved setup phases. Do not turn unfinished requirements into user-approved deferrals.
- Phase B closed with verified evidence. The user then approved minimal C–E using existing integrations and a labelled manual map, with no new installations. C–E completed with 42 setup tests, smoke, 18-note lint and existing regressions. Application design, implementation and release gates remain separate.

Use actual commands in [[Setup verification and recovery]]. A note or approval is not proof of execution.

Related: [[Decisions (ADRs) MOC]], [[Phase B continuity evidence]], [[Host and application evidence limits]].
