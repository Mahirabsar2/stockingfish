---
description: Create or validate a project-local Markdown vault without community plugin installation.
---
# Vault procedure

This is a portable procedure, not proof of an AndroidHarness command registration.

1. Read `SETUP_SPEC.md` and the vault's existing hot note. Confirm the approved subject, path and publication rules.
2. Run the disposable tests before using `tools/vault_tool.py` on a new real vault.
3. Create only the approved project preset; never pass `--git` inside this already versioned repository.
4. Back up existing files before editing. Add dated frontmatter, one idea per note, an outbound link and an incoming map link.
5. Run `python3 tools/vault_tool.py lint vault`. Fix actual validation failures; do not bypass the validator or enable community code.
