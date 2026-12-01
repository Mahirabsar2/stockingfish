---
type: meta
status: active
created: 2026-12-01
updated: 2026-12-01
tags: []
source: "CLAUDE.md; docs/setup/CONTINUITY.md; tools/vault_tool.py"
---
# Vault rules for AI agents
- Read [[hot]] first, then the relevant MOC in `_maps/`.
- Every note needs frontmatter: type, status, created, updated. Use templates in `_templates/`.
- One idea per note. Filename = clear title. Link with wikilinks (double square brackets); every note links to at least one other note or MOC.
- New material goes to `_inbox/`; file it into a folder and link it from a MOC within the same session.
- Never delete: move stale notes to `_archive/`. Never overwrite a note without reading it first.
- Record the source (URL/path) in `source:`. Copy no more than needed from licensed material.
- From the release worktree root, update `updated:` and run: `PYTHONDONTWRITEBYTECODE=1 python3 tools/vault_tool.py lint vault`.
- Follow [[Setup approval boundaries]]; notes do not authorize a later phase or prove application requirements are implemented.
