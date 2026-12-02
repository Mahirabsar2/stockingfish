# Stockingfish project rules

## Scope and continuity
- This repository is `.worktrees/chess-club` under the AndroidHarness workspace; the older root `main` is not the release app.
- Development branch: `release/4.0.0`. Preserve history; never force-push.
- No global settings, system-directory changes, unrelated workspace edits or new spending.
- Read `.claude/context.md`, then the latest `.claude/handoffs/` record before continuing work.
- Start each chat with a task list from its prompt. Update it at verified milestones.
- Portable `.claude/commands/` files are procedures, not proof of registered AndroidHarness slash commands or hooks.
- Setup approvals are recorded in `SETUP_SPEC.md`; the user repeatedly instructed inline 4.0.0 continuation and APK delivery. Continue the existing implementation, not another setup restart. No subagents.

## Commands
- Existing regression suite: `bash tools/test.sh`.
- Vault smoke test: `PYTHONDONTWRITEBYTECODE=1 python3 tests/test_setup.py`.
- Setup regressions: `PYTHONDONTWRITEBYTECODE=1 python3 -m unittest tests/test_vault_validation.py tests/test_continuity.py tests/test_code_map.py tests/test_setup_publication.py tests/test_setup_final.py`.
- Vault validation: `PYTHONDONTWRITEBYTECODE=1 python3 tools/vault_tool.py lint vault`. Manual map: `python3 tools/code_map.py --write`, then `--check`.
- Android/Compose release commands are in `README.md`, `tools/` and `.github/workflows/build.yml`. Signed CI run 46707644622 built `cff73cf`; later edits require their own successful build and artifact verification.

## Module map
- `src/dev/stockingfish/app/`: current Java capture, recognition, legal tracking, UCI, overlay and UI.
- `vendor/stockfish/stockfish/`: current FULL Stockfish C++ source and NNUE; preserve licenses/provenance.
- `tools/`, `tests/`: build, release, setup validation and regression entry points.
- `docs/setup/`, `vault/`: setup evidence, decisions and local knowledge. Read `vault/00-meta/hot.md` first for vault work.

## 4.0.0 constraints
- Hybrid native: Kotlin/Compose primary UI, Canvas board, C++ Stockfish; Rust only with measured benefit.
- Two independent FULL Stockfish 19 instances, same verified build/NNUE/full-strength policy. No Lite or third classifier engine.
- Move Finder: 0.5–2 seconds; independent configurable longer Deep Analysis budget. No artificial depth/node/NPS limits.
- Deep Analysis calculates and assigns its own EP-based classifications; never claim exact proprietary Chess.com reproduction.
- Confirmed position and user-side-only guidance are mandatory; uncertainty must recover without invented pieces or stale recommendations.
- Keep runtime offline, accessible and responsive. No unrelated personal data or recordings.

## Verification and publication
- Write a failing test before a behavioral change. Preserve unrelated behavior and separate cleanup from features.
- Use existing Context7/official versioned docs for APIs; do not invent options or statistics.
- Back up existing nonsecret files before edits; recovery procedure: `docs/setup/CONTINUITY.md`.
- Never read or publish credential stores, `.env` values, keys, passwords or unsanitized personal diagnostics.
- Project notes/prompts may ship in GitHub/source archives after sensitive-data exclusion.
- Add `prompts.md`, `uncompleted.md`, `completed.md` only after the approved setup phases; completion entries require evidence, and deferred work requires the user's direction.
- A successful GitHub Actions build/test run, matching signed APK and separate source-only archive are the release gate. Do not present 3.2.0 as 4.0.0.
- Never call unrun, partial or failed checks passing. Provider HTTP 403 prevents claiming an independent reviewer ran.
