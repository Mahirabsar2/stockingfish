# Project-local continuity and recovery

The approved Phase B adds portable files, backups and a Markdown vault. It does not install plugins, MCP servers, global settings or application features.

## Runtime limitations

The files in `.claude/commands/` are procedures, **not registered** AndroidHarness slash commands. No project hook or permission-deny configuration has been proved active. Use the explicit manual read/write workflow instead of claiming automation.

AndroidHarness can natively import some Claude-format plugins. Missing `claude` only blocks components that really invoke that executable. Installation/runtime vetting remains a separate phase.

## Start or resume

1. Read `CLAUDE.md`, `.claude/context.md` and the latest `.claude/handoffs/` record.
2. Check `git status --short --branch` in the release worktree, not the older root source tree.
3. Read relevant evidence before repeating an interrupted action. A completed tool result is authoritative.
4. Start/update the chat task list from the user's prompt; continue only an approved phase.

## Session end

Write a concise handoff: objective, verified results, unfinished items, failed attempts, next commands and unresolved decisions. Rewrite context to at most 150 lines. Once the requested prompt/task files exist, check prompt coverage and record only verified completion.

Code-only graph refresh is a requested milestone/session-end habit. No graph tool is installed in Phase B. A later approved phase must verify Graphify or provide an explicitly labelled manual code map; do not claim a refresh happened meanwhile.

## Backup and restore

Initial nonsecret pre-edit backup: `.setup/backups/20261201T114849Z/`.

`MANIFEST.json` records original file paths, sizes and SHA-256 digests for `.gitignore`, `SETUP_SPEC.md` and the initial audit. The original embedded vault utility is separately preserved as `vault_tool.original.py`, SHA-256 `3889d79f2440a9d77144ae27784401c22b49681ba1dfb5bed5919c066f828a6c`.

Before another edit, copy its exact current nonsecret bytes into a new timestamped backup and record the digest. Never back up secret stores into shared storage. New files have no previous version; record their creation instead of fabricating a backup.

Restore only after reading both versions and checking current changes. Copy the chosen backup to a disposable location first and confirm its hash. Preserve the current file before an approved overwrite. Never restore all files blindly or discard newer user edits.

`tests/test_continuity.py` rehearses restoration into a temporary directory, not into the user's working files. The backup directory is ignored and must not enter Git or source archives.

## Vault

`vault/` is one project-local folder of Markdown, readable without an Obsidian install. No Android app installation or community plugin trust has been requested.

The embedded generator was first materialized exactly, then tested. Regression tests demonstrated missing metadata validation, silent duplicate-name overwrite, incorrect folder-qualified links, unlinked notes, missing-vault success and custom path traversal. The working utility rejects these cases. No directory-traversal fixture writes outside its disposable test root.

Each real note needs `type`, `status`, `created` and `updated`, a unique filename, a source and links to the relevant map/related note. Templates are excluded from note linting. Archive stale notes rather than deleting them.

## Checks

```sh
PYTHONDONTWRITEBYTECODE=1 python3 tests/test_setup.py
PYTHONDONTWRITEBYTECODE=1 python3 -m unittest tests/test_vault_validation.py tests/test_continuity.py
PYTHONDONTWRITEBYTECODE=1 python3 tools/vault_tool.py lint vault
bash tools/test.sh
```

Successful setup checks are not a signed APK, a 4.0.0 build or physical TalkBack/Chess.com certification.

## Publication

The user permits project notes/prompts in GitHub and the source archive. Keep credentials, private settings, `.env` values, signing material, unsanitized diagnostics, backups, caches and APKs out. `.gitignore` is a preventive default, not a secret scanner or a guarantee about tracked files.

`prompts.md`, `uncompleted.md` and `completed.md` are intentionally scheduled after the approved setup phases. Do not silently mark current work deferred or copy missing historical messages as if they were available.
