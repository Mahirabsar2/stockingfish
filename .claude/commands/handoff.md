---
description: Record verified Stockingfish state before stopping or changing context.
---
# Handoff procedure

This is a portable procedure, not proof of an AndroidHarness command registration.

1. Read the current context and Git status in the release worktree.
2. Record objective, verified outcomes with evidence, unfinished work, failed attempts, exact next commands and open user decisions in `.claude/handoffs/<date>-<topic>.md`.
3. Rewrite `.claude/context.md` to at most 150 lines. Preserve unresolved failures and phase-approval boundaries.
4. Update the live task list. Once the requested task records exist, check prompt coverage and add only verified completion entries.
5. Exclude credentials, personal screen content and unsanitized diagnostics. Do not claim a graph refresh, test or release action that was not executed.
