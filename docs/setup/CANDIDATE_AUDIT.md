# Stockingfish project setup candidate audit

Date: 2026-12-01
Phase: A — read-only compatibility and provenance audit
Status: Initial candidate dispositions recorded; executable/script vetting remains incomplete for integrations not installed. No installation, global setting change, hook repair or application-code change was performed in Phase A. A Phase B review corrected the overly broad host-incompatibility conclusion below.

## Executive disposition

Use project files first and retain existing AndroidHarness integrations. CORRECTION: AndroidHarness's native `app_plugins` tool can inspect/import Claude-format plugins and supports project scope; existing imported skills demonstrate that capability. The absence of the `claude` executable blocks commands that actually launch Claude Code, not all plugin skills, agents or mapped hooks. The initial blanket incompatibility statement was wrong. Native inspection is not an installation or a runtime smoke test: independently verify each imported component, event mapping, tool-name matcher, subprocess, scope and credential path before activation. A Markdown vault and manual handoff workflow do not require installing a plugin.

Candidate shortlist for a separately approved later phase:

1. **Graphify `graphifyy`**, conditional project-local code-only candidate. Verify its CLI syntax, native dependencies on Android/Python 3.14, source/license and a disposable smoke test before use. Python version compatibility alone is insufficient; no install or CLI invocation was performed.
2. **One inspected project-local continuity procedure**, written in repository files, not a memory worker. The AndroidHarness task list, workspace memory and Markdown files already provide the required state surfaces.
3. **Existing Context7 connection**, retained. No second Context7 server or API key.
4. **Existing design skills**, retained for the native UI work. No duplicate UI plugin.

Do not install in the current setup:

- Components that invoke a missing Claude Code executable: blocked until a separately approved supported alternative exists. Instruction-only components and mapped hooks remain conditional native-import candidates, not blanket-incompatible.
- New paid/keyed service registrations are not approved. A service requiring a key is not automatically paid; this audit did not establish available free quotas or existing account access. Existing host search/fetch tools cover the present need.
- GitHub MCP: `gh` and the native GitHub tools already cover the workflow at lower integration cost.
- Playwright/browser MCP: no web product is the 4.0.0 target; browser tools already exist for the bounded UI preview need.
- `agentmemory` or `claude-mem`: conflict with the project-local file/vault decision and add background persistence.
- Headroom and context-mode together: overlap. Context-mode has an unverified hook/runtime fit; Headroom is a second proxy. Neither is needed for this AndroidHarness run.
- Obsidian community plugins: not required for a plain Markdown vault. No desktop Obsidian command was found; this does not establish whether the Android app is installed.
- Language analyzers unrelated to the first-party build: no Rust compiler exists, and Java/C++/Python/JS checks already exist or are covered by the project build. Add only after a measured need.

## Evidence and limits

### Project baseline

- Release worktree: `.worktrees/chess-club`.
- Branch: `release/chess-club`.
- HEAD at audit: `18f4170b6e062eea11c5e94b03de965b1198d9c8`.
- Repository: `Mahirabsar2/stockingfish`.
- Tracked files: 505; counted first-party/vendor source lines from the selected language globs: 64,231.
- Existing test command: `bash tools/test.sh`.
- Earlier authoritative result in this session: JVM/core/UI/theme/analysis/engine/live/render checks passed, 151,319 exact classification/pixel/memory assertions passed, and 12 Python tests passed. This is 3.2.0 evidence, not 4.0.0 evidence.
- Current untracked items observed before this report: `tests/__pycache__/`, `tools/__pycache__/`. They are not part of this audit and must not be silently deleted or committed.
- No existing repository `CLAUDE.md`, `.claude/`, `Cargo.toml`, `pyproject.toml`, `Makefile` or project plugin `SKILL.md` was found in the release worktree.

### Host capability

Available and executed: Git, GitHub CLI, Node/npm/npx, Python 3.14, pip, Java 21, D8, aapt2, Android API 35 platform, and the existing AndroidHarness tools.

Not located on PATH: `claude`, `uv`, `obsidian`, `cargo`, `rustc`.

A Gradle version command was attempted earlier and failed before a build with:

```text
Gradle could not start your build.
Could not initialize native services.
Failed to load native library 'libnative-platform.so' for Linux aarch64.
```

Do not use Gradle as proof of readiness. The current project intentionally uses the Gradle-less Java/D8/aapt2 path. Compose/Gradle conversion is a later 4.0.0 build gate.

The directly executed Superpowers wrapper was mode `0600`, not executable. Results:

- Direct invocation: exit `126`, zero stdout, permission-denied stderr.
- Explicit invocation through the active Bash interpreter: exit `0`, 3,547 bytes of hook JSON, zero stderr.

This identifies a permission/execution-path failure in the installed plugin wrapper. It does not authorize a global chmod or plugin edit. The AndroidHarness session continued without repairing it.

### Existing AndroidHarness plugins

`app_plugins list` reported these installed globally, enabled and auto-updating:

- Context7 `0.0.0`
- frontend-design `0.0.0`
- superpowers `7.0.2`
- ui-ux-pro-max `2.15.0`

This is host metadata, not verified upstream provenance. They were not disabled, updated, duplicated or reinstalled. The installed design/process skills are already usable in this host.

## Candidate matrix

### Claude Code plugins and skills

| Candidate | Evidence inspected | Disposition | Main risk / reason |
|---|---|---|---|
| `claude-code-setup` | Native inspection imports `1.0.0` and exposes `claude-automation-recommender`; official Anthropic source | Conditional native import | Instruction component is recognized by AndroidHarness. Adapt Claude-specific recommendations; no runtime/install test or full pinned-source vetting yet. |
| `claude-md-management` | Native inspection `1.0.0`, skills `claude-md-improver` and `revise-claude-md` | Conditional native import | Host recognizes skills. Read/pin complete source and smoke-test file scope before any install; no CLI needed merely to read a skill. |
| `code-simplifier` | Native inspection `1.0.0` exposes agent component | Conditional native import | Agent definition is recognized. Actual delegation is currently blocked by the observed provider HTTP 403, not proven universally incompatible. |
| `security-guidance` | Native inspection `2.0.21` maps command hooks; README and bootstrap script excerpt read | Hold: defaults violate scope/cost assumptions | Current SessionStart bootstrap may create a user-profile SDK environment; default LLM reviews add provider use. Verify pattern-only disable flags and a project-local state directory through complete source review before proposing activation. Host hook support exists; this plugin's actual matchers/runtime are untested. |
| `commit-commands` | Native inspection `1.0.1` exposes commit skills | Conditional but redundant | Native Git/gh tools cover the work. Skill imports are possible; adapt command/tool references, inspect destructive clean-gone behavior and benchmark before duplication. |
| `pr-review-toolkit` | Native inspection `1.0.1` exposes a review skill and six agents | Conditional; delegation currently failing | AndroidHarness recognizes agent components. Provider HTTP 403 prevents claiming independent reviews; no plugin runtime verification yet. |
| `code-review` | Native inspection `1.0.1` exposes a review skill | Conditional/redundant | Multi-agent/provider requirements need verification. No independent code review was executed. |
| `code-modernization` | Native inspection `1.1.0` maps skills, agents and telemetry hooks; StopFailure event is skipped as unsupported | Hold for source/default review | Partial host import is demonstrated, not complete runtime compatibility. Verify telemetry defaults, directory scope, missing-event impact and subprocess requirements. Do not claim telemetry is enabled merely because its script exists. |
| `claude-security` | Native inspection `0.13.1` recognizes skills/agents/hooks; UserPromptExpansion event is skipped | Hold for full review | Needs verification of CLI/hosted paths, provider costs, event mapping and project-only state. Metadata import alone does not establish agentic review functionality. |
| Caveman | `JuliusBrussee/caveman`; app inspection `5.1.0`; Apache-2.0; Node/Python hooks | Already active as response style / not installed into project | Global-style behavior must not be duplicated. Its hooks cannot be assumed runnable; no project install. |
| `context-mode` | `mksglu/context-mode`; app inspection `2.2.4`; package metadata says Elastic-2.0; GitHub API license was `NOASSERTION`; Node `>=24.15` | Defer/block | Adds MCP, multiple lifecycle hooks, local FTS5 storage and session continuity. It overlaps file handoffs and has a license metadata discrepancy. It cannot repair the current wrapper in this host. |
| Matt Pocock skills | Native inspection `1.3.2` recognizes skill collection; GitHub MIT metadata | Conditional native import | Host can read the skills. Prefer a vetted relevant subset; bundled grill/TDD/workflow skills overlap. Full source and license review still required before vendoring. |
| `agent-skills` | Native inspection `0.6.18` recognizes skills/agents and Node requirement; GitHub MIT metadata | Conditional, low priority | Import metadata works; actual execution, scripts, scope and incremental benefit remain unverified. Avoid loading the whole overlapping collection. |
| `cloudflare/security-audit-skill` | Native inspection recognizes security-audit skill and Node requirement; GitHub MIT metadata | Conditional; no audit executed | Delegation tools exist but provider attempts failed. Review all helper scripts and output paths, then request a capped security-audit phase before running it. |
| `spec-kit` | GitHub API: MIT, active, high maintenance signal | Defer/block | Overlaps the already completed interview/spec/plan flow. No verified AndroidHarness integration. |
| `ui-ux-pro-max-skill` | App inspection `2.15.0`; already installed globally; searchable design database and Compose stack listed | Retain existing; no reinstall | Relevant to UI redesign, but reinstallation would be duplicate global mutation. Use only after reading skill instructions. |
| frontend-design | Already installed globally and loaded | Retain existing | Relevant design guidance; no duplicate install. |
| Superpowers | Already installed globally and loaded | Retain existing with wrapper limitation documented | SessionStart direct wrapper fails with 126; explicit Bash execution works. Do not modify global plugin in Phase A. |
| `browser-use` | GitHub API: MIT, active | Not relevant | Native Android app is the target; existing browser tools cover bounded web previews. |
| `humanizer` | GitHub API: MIT, active | Not relevant | Writing-style tool, not a 4.0.0 engineering dependency. |
| `claude-seo` | GitHub API: MIT, active | Not relevant | No SEO product in scope. |
| `marketingskills` | GitHub API: MIT, active | Not relevant | No marketing deliverable in scope. |
| `ponytail`, `i-have-adhd` | No canonical verified source/runtime result in this audit | Skipped | Identity and compatibility are unresolved; Caveman-style concise output is already active. |
| `find-skills` / `skills.sh` | Attachment warning says inspect before install; no host need | Skipped | Discovery tool is not required when the named candidates are already audited. |
| Observe, Security Sweep, One Skill, Cost Guardian, Claude Video, OmniRoute | Attachment labels these as unverified candidates; no canonical verified installation | Skipped | Identity, permissions, telemetry and host compatibility remain unresolved; no need for 4.0.0. |
| AI engineering bootcamp pack | Attachment describes it as 500+ lessons | Not relevant | Learning material, not a project dependency. |

### MCP and external service candidates

| Candidate | Evidence inspected | Disposition | Main risk / reason |
|---|---|---|---|
| Context7 | Existing connected Context7 tools; library resolution and docs query both returned official Android Compose sources | Retain existing | Already provides version-aware docs. No second server or API key. |
| Firecrawl | Attachment identifies optional paid API; current host has `web_fetch` | Blocked by no-spending policy | Paid/keyed service not needed. |
| Graphify MCP | Graphify repository v8 and official docs inspected | Defer; prefer CLI code-only | The CLI can build a local deterministic AST graph without an LLM/API key. MCP adds tool-definition cost and has no verified AndroidHarness connector. |
| Playwright/browser MCP | Microsoft repo metadata inspected; Apache-2.0 | Not relevant/defer | No web app is being shipped. Existing browser tool is sufficient for the permitted preview workflow. |
| GitHub MCP | Official repository metadata inspected; MIT | Skip | `gh`, native GitHub tools and existing auth already cover repo/release operations. Duplicating it increases surface. |
| Tavily | Attachment only; no key supplied | Blocked | Requires a key/service; no new spending. Existing web search works when providers are available. |
| Brave Search MCP | GitHub metadata: MIT; no key supplied | Blocked | Requires external service credentials; existing web search already provides this role. |
| Exa MCP | GitHub metadata: MIT; no key supplied | Blocked | Requires external service/account; no new spending. |
| `mcp-omnisearch` | GitHub metadata: MIT, low adoption relative to alternatives; aggregates keyed providers | Skip | Overlaps existing web search and multiplies credentials/data paths. |
| Serena-style LSP | Repository metadata/license classifier read | Defer | No LSP/runtime smoke test or full license review. Absence of Rust/Claude does not establish a requirement or incompatibility for this Python-based tool; a narrower manual map suffices now. |
| Crawl4AI | GitHub metadata: Apache-2.0 | Not relevant/defer | No mass crawl is approved; official docs and bounded fetches are sufficient. |

### Graph, vault and reference candidates

| Candidate | Evidence inspected | Disposition | Main risk / reason |
|---|---|---|---|
| Graphify `graphifyy` | PyPI `0.9.124`, official Graphify-Labs repository v8 and pyproject, official install docs | Conditional later candidate | Python range matches, but numpy/tree-sitter/networkx/rapidfuzz and grammar modules were absent. Verify Android native build feasibility and actual code-only CLI syntax; the previously written extract command was not executed or established by --help. No installation approved. |
| Embedded `vault_tool.py` | Complete script read in the attached prompt | Shortlist for later Phase D | Must be materialized and tested in a disposable fixture first. It is not yet a repository file. |
| Obsidian core | Official “Create a vault” help page read | Use Markdown without app install | No Obsidian executable detected. The requested local vault is a folder of Markdown and can be versioned without community plugins. |
| Dataview, Templater, Obsidian Git, Omnisearch | Attachment candidates only; full plugin sources not audited | Defer, not install-vetted | No need for community code to create a Markdown vault. No assertion about whether the Android Obsidian app is installed. Bases, Canvas, Graph, Backlinks, Properties and Templates are core features, not equivalent third-party installs. |
| MediaWiki/Pandoc/`mwparserfromhell` | Attachment source-ingestion guidance | Defer | No wiki ingest approved yet. Do not add broad scraping dependencies. |
| Openverse/Wikimedia/Smithsonian/NASA/Europeana | Attachment reference candidates | Defer | Use only for a specifically approved visual/reference question; no downloads in Phase A. |
| arXiv/Semantic Scholar/OpenAlex/Sourcegraph | Attachment research candidates | Defer | Official docs and bounded web fetches suffice for current 4.0.0 research. |

### Deterministic analyzers and prerequisites

| Candidate | Observed status | Disposition |
|---|---|---|
| Existing Java/C++/Python/JS checks | `tools/test.sh`, native build scripts and JS tests present | Use existing checks first. |
| `cloc` / `tokei` | Not required for the baseline; deterministic shell inventory already completed | No install in Phase A. |
| detekt/ktlint/SpotBugs/ArchUnit/`jdeps` | Kotlin migration not started; analyzer installation was not checked individually | Defer new analyzers. Java is already installed; do not infer jdeps absence from a check that did not query it. |
| Rust clippy/cargo-udeps | `cargo` and `rustc` unavailable | Defer; only add Rust after a measurable application benefit is proven. |
| ruff/mypy/vulture/radon | Python is used for release/tests, but no need to add analyzers before setup files exist | Defer; use existing Python tests and standard checks. |
| `fallow` / JS health tooling | Vendored Fenshot contains JS/TS, but it is third-party reference code, not the 4.0.0 first-party surface | Defer; do not audit all vendor code by default. |
| staticcheck | No Go source in the project | Not applicable. |
| jscpd/Semgrep | No baseline need established | Defer; add only against a named finding or approved security phase. |
| Android SDK/NDK | Java/D8/aapt2/API35 were available; project build scripts use the Gradle-less route; Android NDK is a CI prerequisite | Recheck only at build gate. Do not install a second toolchain now. |
| Obsidian/Claude CLI/uv/Rust | Listed commands not located on inspected PATH | Do not infer Android app presence from PATH. Docker/WSL were not individually queried and are not approved prerequisites. |

## Provenance and maintenance snapshot

Selected public source metadata was read on 2026-12-01:

- `anthropics/claude-plugins-official`: Apache-2.0, active, 48,845 stars at inspection.
- `Graphify-Labs/graphify`: v8 default branch, Apache-2.0 plus MIT notices, active, 155,652 stars at inspection; 1,781 open issues/PRs is a maintenance-risk signal, not proof of a defect.
- `mksglu/context-mode`: active, package metadata `2.2.4`, Elastic-2.0 in package, GitHub API license `NOASSERTION`; requires Node `>=24.15.0`.
- `mattpocock/skills`: MIT, active, `1.3.2` in app inspection.
- `JuliusBrussee/caveman`: Apache-2.0, active, `5.1.0` in app inspection.
- `headroomlabs-ai/headroom`: Apache-2.0, active.
- `upstash/context7`: MIT, active; existing Context7 connection is already working.
- `anthropics/skills`: repository metadata did not declare a GitHub license; do not infer one from repository ownership.
- MCP repositories inspected: GitHub MCP MIT; Playwright MCP Apache-2.0; Brave/Tavily/Exa/OmniSearch MIT; Firecrawl MCP MIT; Serena license `NOASSERTION`.

Stars, issue counts and last-push timestamps are snapshots. They are not security audits or compatibility proofs.

## Security and privacy findings

- Plugins can run commands with the host user's privileges. The official plugin repository explicitly warns that Anthropic does not control third-party MCP/plugin contents or guarantee safety.
- The inspected `security-guidance` plugin has a pattern-only layer that can work without credentials, but its LLM/agentic layers add network and credential paths. It is not installed here.
- `code-modernization` exposes telemetry hook settings. No telemetry-capable candidate is approved for this local-only setup without a separate decision.
- `context-mode` stores local session/search state and adds hooks plus an MCP server. This overlaps the requested project files; defer it.
- The Superpowers wrapper failure is permission/path execution, not evidence of malicious behavior. The working explicit-Bash path proves the script content can run under the current toolchain; it does not justify changing file mode in app-managed storage.
- No secrets, keystores, tokens, environment dumps or personal screen captures were read or written by this audit.

## Phase A verification

Observed:

- The supplied master setup attachment: 557 lines, 62,353 bytes, SHA-256 `7349eac570948f7188631e26b76ade2956e672bec1025784db32d450488e49fe`.
- The baseline project test result is recorded in `docs/verification.md`; no 4.0.0 test was claimed.
- Candidate source pages, native import manifests or metadata were read for identified candidates. Unknown names and uninspected sources have explicit evidence gaps; the audit is not a complete executable/security vetting of every candidate.
- No package install, plugin install, MCP registration, global setting edit, hook repair, branch switch or app-code edit was performed in Phase A.

## Review correction and approval boundary for next phase

A Phase B read-back corrected the initial blanket plugin-incompatibility claim. AndroidHarness native plugin imports are real; only specific CLI/event/provider paths may be blocked. Phase B approval covers continuity/backup/vault work only and does not authorize any plugin installation, so the correction does not expand its mutation scope.

Phase A recommends approval of a bounded Phase B continuity foundation only:

1. Create `release/4.0.0` from the current release branch, after checking for any new untracked state.
2. Add concise project rules, context and handoff procedures under the release worktree.
3. Add the local Markdown vault using the embedded tool only after disposable-fixture tests.
4. Add the user-requested prompt/task records after the approved setup phases, as specified in `SETUP_SPEC.md`.
5. Do not install plugins or MCPs in Phase B.

A later separate approval is required for Graphify installation. The recommended fallback is a manual code map if its project-local install or code-only smoke test fails. This report does not approve Phase B, Graphify, plugin installs or Stockingfish 4.0.0 code changes.
