# Stockingfish project setup specification

Date: 2026-12-01
Status: Approved minimal setup A–E completed on 2026-12-01. Phase B results are in `docs/setup/PHASE_B_RESULTS.md`; the user subsequently selected “Approve minimal setup; existing tools, manual code map”. Final C–E evidence is in `SETUP_REPORT.md` and `INSTALL_LOG.md`. No new plugins/MCPs/global changes were installed. Stockingfish 4.0.0 application design/implementation remains the next approval gate.

## 1. Purpose and governing request

Configure a small, verifiable, project-local development environment for Stockingfish before resuming the approved hybrid-native 4.0.0 rebuild. Inspect every plugin, MCP, skill and supporting tool named in the supplied master setup, but install only items verified to work in this environment, within the approved phase and without new spending. Do not treat a catalogue listing, marketing claim or an example command as proof of compatibility.

Source: `.harness/attachments/1201-160009-ec9020dc-CLAUDE_CODE_MASTER_SETUP (1) (1).md`, relative to the selected workspace. The complete 557-line, 62,353-byte attachment was read, including the embedded vault script and source list. The operating prompt runs from `=== BEGIN PROMPT ===` through `=== END PROMPT ===`; the subsequent notes provide research leads, not verified installations.

The latest user decisions below take precedence over example defaults in that attachment. This specification approves no installation by itself. Each implementation phase requires a presented plan and a go-ahead.

## 2. Decisions from the Phase 0 interview

- Scope: Stockingfish only. No global setup changes, system-directory changes or changes to unrelated workspaces.
- Environment: AndroidHarness on Android, not a verified Claude Code installation. Adapt commands and integration points to the actual host; do not pretend Claude Code slash commands or hooks execute here.
- Outcomes: a verified signed APK and separate source archive; reliable recognition and stale-position prevention; two full-strength Stockfish 19 instances; original native UI and accessibility; persistent diagnostics/data/migrations; Rust only where measurements justify it.
- Installation policy: inspect every named integration. Install only verified compatible project-local items; explain every skipped, deferred, overlapping or unsupported item.
- Spending: no new subscriptions, purchases or paid API consumption. Existing access and free options only. Do not acquire additional credentials or change providers/models to bypass a failed service.
- Memory: project-local files and a local Obsidian-compatible vault, not a new cross-project memory service.
- Publication: the user explicitly permits project notes and prompts in GitHub and source archives. This supersedes the earlier offered private-note default, but does not permit publishing secrets, unrelated personal information or unsanitized diagnostics.
- GitHub autonomy: the user delegates repository push, tag, release and APK delivery after verification. This is not permission to rewrite history, force-push or change unrelated repositories.
- References: official Android, Stockfish/NCM and Chess.com documentation; Lichess and established chess apps for usability inspiration; license-reviewed open-source recognition and chess libraries. No proprietary asset or branding copying.
- Graph: code-only refresh at verified milestones and session end; use an explicitly documented manual fallback if automatic refresh is unsupported. Do not send documents or vault notes to an additional model for graph extraction.
- Output: concise English conversation; normal professional prose in code, documentation, commits and reports.
- Release authority: successful GitHub Actions build and tests are the required gate, not an APK file merely existing locally.
- Device checks: Android 13/API 33 ARM64 is the primary device. Physical Chess.com checks require a permitted test session and the host's separate phone-control approval. No unnecessary recording or unrelated screen-data collection.
- Test honesty: run and record checks; fix failures or document them. A documented failure does not become a passing check. Material unresolved safety, synchronization, signature or release-integrity failures block calling the release ready.

### Task and prompt records requested by the user

After the interview and approved setup phases, create:

- A task list at the start of each chat, derived from that chat's prompt. Keep the live task list updated at verified milestones.
- `prompts.md`: preserve the user's available task prompts and references to attachments; check each requirement against implementation and evidence. Redact credentials or sensitive unrelated information if present, and mark any redaction. Do not invent missing historical messages or claim excerpt-only chats were read end to end.
- `uncompleted.md`: explicitly deferred work the user asks to do later, with the user's reason or trigger where available. Do not use this file to silently defer current requirements.
- `completed.md`: only verified completed work, with a relevant commit, file or test result. Keep partial and untested work out of completed entries.

These records have not yet been created. Reading the master attachment, completing the interview and writing this specification do not mean the setup or application is complete.

## 3. Project and environment baseline

### Authoritative source tree

- Selected workspace root: `/storage/emulated/0/Android/data/com.androidharness.app/files/workspace`.
- Actual release repository worktree: `.worktrees/chess-club` under that root. Repository-relative paths in the remaining sections refer to this worktree unless stated otherwise.
- Repository: `Mahirabsar2/stockingfish`.
- Observed current branch: `release/chess-club`.
- Observed HEAD: `18f4170b6e062eea11c5e94b03de965b1198d9c8`, the 3.2.0 classification-rendering and learned-theme update.
- Tracked changes at inspection: none. Existing untracked `tests/__pycache__/` and `tools/__pycache__/` are not new work and must not be committed or deleted as a cleanup shortcut.
- The older source tree on root `main` is not the current release app. Do not overwrite it or make Git operations against it accidentally.
- Before implementation commits, establish the separate `release/4.0.0` branch from the verified current release baseline, preserving history and existing local files. No branch switch has occurred during this interview.

### Observed capabilities and limitations

- Git, GitHub CLI, Node, npm, Python, pip, Java and Gradle commands are on PATH. Java 21, D8, aapt2 and API 35 `android.jar` were executed/located earlier in this session. Do not repeat that completed work solely to obtain the same result.
- `claude`, `uv`, `obsidian`, `cargo` and `rustc` were not located on the inspected PATH. This is not proof that an Android app is absent; do not claim more than the check established.
- A previous Gradle startup attempt failed to load `libnative-platform.so` for Linux aarch64. A piped shell command returned zero despite that failure; Gradle readiness is therefore NOT established. A supported native-services workaround or CI build route must be verified before relying on Gradle.
- The existing app uses a custom Java/D8/aapt2 build, native C++ engines and ONNX Runtime, not a Kotlin/Compose Gradle application. Its current rules implementation supports standard chess only. Its Lite verification role and depth limits are existing behavior to replace under the later 4.0.0 application plan.
- Four delegated research tasks failed with provider HTTP 403. They returned no research findings. Continue directly; do not repeatedly dispatch the same failed calls or claim independent review.
- The reported Superpowers SessionStart hook exited with code 126 / permission denied. Its cause and repair are unverified. Inspect the exact script, invocation and storage execution constraints before any change; do not recursively chmod plugin directories or modify global plugins.
- Privileged phone runner/root access is not ready. Ordinary workspace work is available. Phone control and installation remain separately gated by the host.
- No secret values were requested or copied. A configured GitHub credential is not proof that any new push or release succeeded.

### Existing global integrations: observe, do not alter

The installed-plugin listing reported Context7 `0.0.0`, frontend-design `0.0.0`, Superpowers `7.0.2` and ui-ux-pro-max `2.15.0`, enabled globally with automatic updates enabled. Those are host-reported metadata, not independently verified upstream provenance. Do not disable, update, uninstall or duplicate them globally. Verify source/version and project applicability before relying on their executable behavior. Existing attached Context7 tools can be assessed without installing a second server.

### Already executed application baseline

The earlier `bash tools/test.sh` invocation completed successfully on the current 3.2.0 tree: 239 focused JVM assertions, 151,319 classification/pixel/memory assertions and 12 Python tests. This is historical evidence from this session, not a new run, not a 4.0.0 test result, and not device-endurance, TalkBack or universal-theme certification.

Actual live-device uncertainty failures, exact supplied Deep Sea artwork, full theme coverage, installation/launch and TalkBack remain unverified unless new evidence is obtained.

### Measurements that must not be invented

Claude Code `/context`, `/cost`, `/plugin` Errors and `claude mcp list` are not presently executable equivalents in this host. If the app exposes reliable equivalents, record their real output. Otherwise mark unavailable and use labelled proxies such as instruction bytes, enabled integration/tool counts, returned output size and measured elapsed task time. Do not convert a proxy into claimed token savings or claim a marketing percentage as measured improvement.

## 4. Architecture and scope of the setup

Use files for project continuity, a Markdown vault for human-readable knowledge, and a code-only structural graph for navigation. Avoid overlapping automatic memory workers. Prefer existing host tools, `git` and `gh` over adding an MCP that only duplicates them.

All source/document changes belong in the actual release worktree. Host-managed project plugin or skill metadata may require the selected workspace's `.harness/` area; record that exact scope and do not alter the older root source tree. Verify which project instruction file and hook mechanisms AndroidHarness actually loads before relying on them.

Proposed repository files/directories:

- `SETUP_SPEC.md`: this approved decision record and phase plan.
- `CLAUDE.md`: concise portable project rules, at most 120 lines; no large automatic imports.
- `HARNESS.md` or a minimal host-supported equivalent only if verified necessary; avoid duplicating all rules.
- `.claude/context.md`: rolling project state, at most 150 lines, rewritten rather than endlessly appended.
- `.claude/handoffs/`: concise session-end/recovery records, including failed attempts and exact next checks.
- `.claude/commands/`: portable interview, handoff, resume, refactor-plan, reference-scan and vault procedures. Files alone are not evidence that slash commands are registered in AndroidHarness.
- `vault/`: one Stockingfish project vault, linked architecture, decisions, module notes, runbooks, research, changelog, maps and templates.
- `knowledge/INDEX.md`, `knowledge/clean/`: small, versioned, source-attributed technical references; large raw downloads excluded from the public source archive.
- `references/`: approved visual/code reference index, licenses and attribution; no copied proprietary app assets.
- `graphify-out/` or a documented fallback report: code-only graph/report, with volatile caches ignored.
- `CODEBASE_MAP.md`, `INSTALL_LOG.md`, `SETUP_REPORT.md`: verified structure, integration provenance/rollback and final results.
- `tools/`: tested vault validation, graph refresh and prompt-coverage helpers where justified.
- `prompts.md`, `uncompleted.md`, `completed.md`: added at the user-requested point after approved setup phases.

Do not add empty files or dependency packages merely to imitate a professional app. Room databases, DataStore preferences and structured runtime diagnostic exports belong to the later application implementation, not to this environment setup.

## 5. Complete candidate inspection register

Every named item below receives a recorded disposition: existing/usable, install after phase approval, documented alternative, deferred, unavailable, incompatible, paid, redundant or not relevant. Similar names are not interchangeable; verify canonical source and identity. References to services and platforms are research leads, not permission to subscribe or change accounts.

### Plugins and skill collections

1. Official setup/workflow candidates: `claude-code-setup`, `claude-md-management`, `code-simplifier`, `security-guidance`, `commit-commands`.
2. Context/output candidates: Caveman, `context-mode`, `headroom` / `headroom-ai`.
3. Matt Pocock skills: `grill-me`, `handoff`, `tdd`, `improve-codebase-architecture`, `grill-with-docs` and the named collection.
4. Modernization/review/security: `code-modernization`, `pr-review-toolkit`, `code-review`, `cloudflare/security-audit-skill`, `claude-security`.
5. Memory alternatives: `agentmemory`, `claude-mem`; do not activate their cross-project/cloud recording in conflict with the user's project-local file-memory choice.
6. Specification/lifecycle: GitHub `spec-kit`, Addy Osmani `agent-skills`, official `skill-creator`, Superpowers.
7. UI/writing/marketing: `ui-ux-pro-max-skill`, `browser-use`, `humanizer`, `frontend-design`, `claude-seo`, `marketingskills`.
8. Other named candidates requiring identity verification: `ponytail`, `i-have-adhd`, `find-skills` / `skills.sh`, the AI-engineering-from-scratch bootcamp collection, Observe, Security Sweep, One Skill, Cost Guardian, Claude Video and OmniRoute.
9. Project-derived skills/procedures proposed in the attachment: stack/framework review, release-checklist, wiki-ingest, reference-hunt/reference-scan, make-vault and refactor-plan. Create only justified, inspected project-local versions; do not use a user-global skill writer for a project-only requirement.

### MCPs and navigation tools

10. Context7, Firecrawl, Graphify MCP, Playwright/browser MCP and GitHub MCP.
11. Tavily, Brave Search, Exa, `mcp-omnisearch`; Kagi/GitHub/Firecrawl capabilities mentioned through the aggregator.
12. Serena-style LSP tooling and the host's existing browser/code-navigation facilities as overlap candidates.

A remote MCP requiring a new paid account/key or a capability not exposed by the host must be marked blocked/skipped, not silently replaced with a fabricated tool. The already available host research tools are valid fallbacks where sufficient.

### Graph, vault, ingestion and reference tools

13. Graphify / PyPI `graphifyy`: establish the canonical repository, package, license and actual code-only behavior before installation. Verify CLI options instead of copying the attachment's examples blindly.
14. The embedded `vault_tool.py`: preserve the supplied version when first materializing it, test it in a temporary fixture, and separately document/test any needed fixes. Do not claim its advertised tests were run here. In particular, validate duplicate filenames, frontmatter and broken-link/orphan behavior.
15. Obsidian core capabilities: Canvas, Graph, Backlinks, Properties, Templates and Bases; community candidates: Dataview, Templater, Obsidian Git and Omnisearch. A Markdown vault can work without installing the Obsidian Android app or community plugins.
16. `claude-conversation-extractor` pattern: inspect privacy/support before any chat import. History search exposes excerpts, not complete transcripts; never claim otherwise or access internal app databases to work around that limit.
17. MediaWiki Action API/export/dumps, Pandoc, `mwparserfromhell`, Crawl4AI, source-repository documentation and generated Javadoc/rustdoc/typedoc/pydoc.
18. Openverse, Wikimedia Commons, Unsplash, Pexels, Pixabay, Smithsonian, NASA and Europeana as reference-source candidates; arXiv, Semantic Scholar, OpenAlex and Sourcegraph as research-source candidates. Verify terms/license/availability only when relevant; no account creation or mass crawl by default.

### Deterministic analyzers and prerequisites

19. `cloc` / `tokei`; existing build/test/lint commands and Git hotspot analysis.
20. Java/Kotlin: detekt, ktlint, SpotBugs, ArchUnit and `jdeps`.
21. Rust: clippy and cargo-udeps; Python: ruff, mypy, vulture and radon.
22. JS/TS: fallow audit/health; Go: staticcheck; cross-language: jscpd and Semgrep.
23. Host prerequisites and named build/CLI tools: git, gh, Node/npm/npx, Python/pip/uv, Java/Gradle, Android SDK/NDK and Obsidian availability. Docker/WSL and other desktop assumptions are not Android capabilities merely because the attachment names them.

Analyzers irrelevant to first-party project languages must receive a reasoned not-applicable disposition rather than an unnecessary install. Existing vendored JS/TS code alone does not justify auditing every dependency or adding all analyzers.

## 6. Verification and installation protocol

For each candidate, record canonical URL, source/maintainer, license, version or commit, maintenance signals, relevant open security issues where accessible, exact execution behavior, data/network access, project-scope support, overlap, expected benefit, three-line risk summary, proposed verification and exact rollback. If a source cannot be verified, mark it unresolved rather than guessing.

Read skill bodies, scripts, hook declarations and install scripts before executing them. Do not pipe downloaded text into a shell. Prefer pinning releases or commits. Do not run an installer that writes globally merely because a project-local installation was requested.

Inspect all candidates, but install one item at a time only after approval of its phase/list. Existing equivalents are not duplicated by default. Benchmark overlapping tools before adding a second one. After a deterministic failure, inspect the cause and change the approach; permit only the attachment's bounded alternate attempt before recording the block.

Back up every existing file before modifying it. To honor no-global-change scope, use project-local `.setup/backups/<timestamp>/` for nonsecret project files, excluded from Git/source archives, plus available host file history. Record a manifest and restoration instructions. Never copy credential stores or secret-bearing configuration into shared storage. If a required file cannot be safely inspected/backed up, do not modify it.

Never dump environment variables, `.env` files, tokens, keystores, authentication databases or passwords. Use host-managed credentials and existing signing workflows without exposing values. Host approval cards, API permissions and phone-control restrictions remain in force despite delegated repository autonomy.

If no supported hook can run project-locally, use an explicit handoff/graph-refresh habit and record that automation is unavailable. Do not claim `.claude/settings.json` enforces permissions on AndroidHarness without evidence.

## 7. Approved-plan execution phases

Each phase below is a proposal, not an already completed action. Present the exact phase scope and wait for go-ahead before starting its mutations. An approval timeout is not explicit consent and must not be described as such.

### Phase A: Read-only audit and compatibility shortlist

Covers master phases 1, 1B planning, 4/5/8 candidate inspection and the baseline parts of phase 11.

1. Reuse the completed local baseline; inspect only missing state and uncertain outcomes. Inventory tracked files/languages and existing instructions without broad file dumping or reading secrets.
2. Inspect every candidate in section 5, using primary docs/source and existing host metadata. Do not install or execute downloaded code.
3. Produce the candidate matrix, scope/overlap decisions, risk summaries, baseline measurements and proposed exact files to change. Report unavailable context/cost metrics honestly.
4. Present the minimal compatible installation shortlist and a phase-specific approval request. Identity-unknown, paid, global-only or incompatible candidates stay recorded as blocked/skipped.

Verification: every section-5 item has a disposition and evidence or an explicit evidence gap. No settings, dependencies or application code were changed during the audit. Deliver the record as `docs/setup/CANDIDATE_AUDIT.md` after permission to create audit outputs.

### Phase B: Reversible project continuity foundation

Covers master phases 2, 3, 6 and the file-based portions of 7/14.

1. Establish the separate 4.0.0 branch safely; create backups/manifests before modifying existing project files.
2. Write minimal project rules, rolling context and handoff/resume/interview/refactor procedures; add tested secret/publication exclusions and source-archive policy.
3. Implement only verified host-supported project hooks/permissions. If unsupported, document the manual workflow instead of installing global workarounds.
4. Rehearse a handoff/resume on a small real task; demonstrate that state can be recovered without reading full transcripts or secrets.

Verification: rules/context meet their length budgets; restoration works on disposable fixtures; Git diff contains only intended project files; no global settings changed.

### Phase C: Approved compatible integrations

Covers master phases 4, 5 and 8 and prerequisite portions of phase 10.

1. Install or enable only items on the approved compatibility shortlist, project-scoped, pinned where supported.
2. Read and verify execution/data paths before activation; keep overlapping memory workers and paid services disabled.
3. Run each integration's supported health check and a real smoke test. Mark a merely installed but unavailable tool as not verified.
4. Record each outcome and rollback in `INSTALL_LOG.md`. If a restart/new run is required to attach tools, write a precise handoff; do not claim the new tools are available in the current run.

Verification: real tool/health results, unchanged global settings, exact scope/provenance, known rollback, honest accounting for all skipped candidates.

### Phase D: Vault, code graph, reference pilot and safe-refactor workflow

Covers master phases 1B execution, 9, 9B, 10, 10B and 12.

1. Generate one project-preset Markdown vault with templates, linked maps, decisions, runbooks, research and a small current-priorities note. No community plugin activation without its approved inspection record.
2. Materialize and test the embedded vault utility before using it on real notes. Validate frontmatter, links, duplicate-name behavior and orphan detection.
3. Build a code-only graph on a bounded first-party source slice. If Graphify is incompatible, produce a clearly labelled deterministic/manual module map with documented limitations; do not call it a verified Graphify graph.
4. Refresh the graph at verified milestones/session end where supported; otherwise record/run the manual equivalent. Exclude generated code, binary networks, caches and large vendored trees from the initial scope.
5. Use Context7 or one small version-pinned official-doc source as the knowledge pilot; record provenance/license and source hashes. Ask before broader ingestion; no unnecessary proprietary article copying or additional model calls.
6. Write a characterization-test-first, small-step refactor procedure tied to the actual build/tests. Separate behavior changes from behavior-preserving cleanup.

Verification: vault lint tests and real vault lint pass; every note is linked; graph freshness/scope is recorded; knowledge index includes license/version/date; the workflow resolves three real code-navigation questions with measured elapsed time and honest output-size/token availability.

### Phase E: Setup verification, reports and requested task records

Covers master phases 11, 13 and 14 and the user's task-file addition.

1. Run the agreed setup smoke test, integration checks, secret/publication checks, backup-restore rehearsal and the existing project test suite where relevant.
2. Write `SETUP_REPORT.md` with installed/skipped versions/scopes, measurements, failures, limitations, rollback instructions and maintenance checklist. Do not claim unobservable savings.
3. After approved setup phases, create `prompts.md`, `uncompleted.md` and `completed.md`, preserve the available user prompts and attachment provenance, and connect requirements to verified evidence.
4. Audit Git/source-archive contents so approved project notes are included while credentials, unsanitized diagnostics, backups, caches, compiled artifacts and APKs are excluded from the source-only archive.
5. Record a verified setup milestone and handoff before resuming the application rebuild.

Verification: the records reflect actual results; no current requirement disappeared into deferred work; all named integrations have a final disposition; no unresolved setup limitation is represented as solved.

## 8. Application rebuild preserved, not implemented by this setup

The user selected hybrid native: Kotlin/Compose primary UI, a custom Canvas board, C++ Stockfish and Rust only where benchmarked reliability/performance justifies it. Preserve Android accessibility, offline operation, explicit capture consent and permitted-use boundaries. Replace the old primary HTML UI rather than cosmetically reskinning it.

Exactly two independent FULL Stockfish 19 instances use the same verified NCM-compatible build, NNUE and full-strength policy. Move Finder searches for 0.5–2 seconds without artificial depth/node/NPS caps; Deep Analysis has an independent configurable longer budget and owns its EP-based classification internally. No Lite, third engine or external classification AI. No invented Elo, ratings, statistics or claims of exact proprietary Chess.com parity.

Critical application priorities remain confirmed-position synchronization, localized recognition recovery, legal Chess960/move support, stale-search invalidation, opaque readable evaluation, user-side-only guidance, accessibility, local structured persistence and sanitized diagnostics. Unsupported/ambiguous themes and obstructed positions must abstain, not invent pieces. Exact Classic/Deep Sea compatibility must be tested against the actual supplied artwork when available.

NCM build selection/provenance, Gradle/Compose build readiness, a justified Rust integration, recognition fixtures, exact artwork and physical test availability remain application-plan gates. The setup does not resolve them merely by documenting them.

The final application release requires successful GitHub Actions build/tests, a correctly signed APK matching the existing certificate, a separately verified source-only archive, exact source revision/provenance, test results and a concise changelog. An existing 3.2.0 APK must never be represented as 4.0.0.

## 9. Approval requested

Approve or amend this specification, then authorize Phase A only: read-only compatibility/source inspection and creation of its audit report. No plugin installation, global change, hook repair, paid service, application code modification or later phase is authorized by that first phase approval.

Before Phases B–E, present their concrete findings, installation/file lists, risks and verification steps for the user's go-ahead. Resume 4.0.0 implementation only after the agreed setup phases and the application-specific design approval gates.
