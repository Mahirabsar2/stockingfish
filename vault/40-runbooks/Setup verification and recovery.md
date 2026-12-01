---
type: runbook
status: active
created: 2026-12-01
updated: 2026-12-01
tags: [setup/verification]
source: "docs/setup/CONTINUITY.md; CLAUDE.md; tests/test_setup.py; tests/test_continuity.py; tests/test_vault_validation.py; tools/test.sh"
---
# Setup verification and recovery

Run from `.worktrees/chess-club`, not workspace-root `main`.

## Resume safely

1. Read `CLAUDE.md`, `.claude/context.md`, the latest `.claude/handoffs/` record and [[hot]].
2. Check `git status --short --branch`; preserve prior edits and confirm `release/4.0.0`.
3. Check [[Setup approval boundaries]]. Do not infer later-phase approval.
4. Read existing files before editing; back up nonsecret files to ignored `.setup/backups/<timestamp>/` with sizes and SHA-256 manifest. Never copy secrets.

## Checks

```sh
PYTHONDONTWRITEBYTECODE=1 python3 tests/test_setup.py
PYTHONDONTWRITEBYTECODE=1 python3 -m unittest -v tests/test_vault_validation.py tests/test_continuity.py
PYTHONDONTWRITEBYTECODE=1 python3 tools/vault_tool.py lint vault
PYTHONDONTWRITEBYTECODE=1 bash tools/test.sh
```

Record command, exit status, exact counts and limitations. After a failed atomic patch, read current files and use a newly validated diff, not stale hunks.

## Restore and handoff

Initial backup `.setup/backups/20261201T114849Z/` includes the original manifest. Continuity tests hash-check and restore into a disposable directory, never overwriting working files. Later backups have their own manifests. A real restore needs current-state inspection and deliberate authorization.

Update context/handoff only after results exist. Keep context below 150 lines and rules below 120 lines. Do not publish backups, credentials, signing material or unsanitized diagnostics. Setup checks are not a signed APK or physical-device certification.

Related: [[Runbooks MOC]], [[Setup approval boundaries]], [[Phase B continuity evidence]].
