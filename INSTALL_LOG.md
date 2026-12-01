# Project-local setup integration log

Date: 2026-12-01
Scope: approved minimal Phases C–E. Existing integrations and a labelled manual code map only.
New packages/plugins/MCP servers installed: **none**. Global configuration changes: **none**.

## Approval and existing integrations

After verified Phase B closure, the user selected: “Approve minimal setup; existing tools, manual code map”. This does not authorize new plugin/MCP installation or application-code changes during setup.

Host listing observed these already-installed global plugins; they were not installed, enabled, updated or reconfigured by this work:

| Existing plugin | Host version | Observed usable surface | Verification limit |
|---|---|---|---|
| context7 | 0.0.0 | Library resolve and Compose documentation query returned actual official-source results | Metadata version is not upstream source provenance; no API compilation implied |
| frontend-design | 0.0.0 | Skill loaded successfully and read for design work | No complete executable/plugin source audit claimed |
| superpowers | 7.0.2 | Existing process skills loaded; direct wrapper limitation remains documented | No global hook repair or independent reviewer result |
| ui-ux-pro-max | 2.15.0 | Listed enabled by host | Not exercised; no runtime health claim |

The existing built-in Caveman, Android, Git and web-documentation skills were also loaded; no user/project skill was installed. Existing Git/file/search tools remain the implementation workflow. Provider HTTP 403 blocked both new read-only delegates; no reviewer ran.

## Final minimal-setup dispositions

This register covers every named candidate family in `SETUP_SPEC.md` section 5. It decides whether to use/install now, not whether an uninstalled candidate is secure. Full source/install-script/runtime vetting of skipped tools was **not** performed. Earlier evidence and gaps remain in `docs/setup/CANDIDATE_AUDIT.md`.

| Candidates | Current disposition | Reason and evidence boundary |
|---|---|---|
| claude-code-setup, claude-md-management, code-simplifier, security-guidance, commit-commands | Do not install | Existing files/Git/skills suffice. Imported metadata in audit is not complete source/runtime vetting; security-guidance bootstrap/cost concerns remain unresolved |
| Caveman | Reuse existing skill surface | Loaded; no new install, token-savings claim or global change |
| context-mode, headroom/headroom-ai | Do not install | Additional context proxies/state/hooks overlap approved files; not install-vetted |
| Matt Pocock collection: grill-me, handoff, tdd, improve-codebase-architecture, grill-with-docs | Reuse available skills/manual procedures only; no collection install | Existing interview/TDD/handoff workflow covers needs; unimported components not runtime-vetted |
| code-modernization, pr-review-toolkit, code-review, cloudflare/security-audit-skill, claude-security | Do not install | No new security/review runtime approved; telemetry/provider behavior needs separate vetting |
| agentmemory, claude-mem | Do not install | Conflicts with local-file/vault scope and unnecessary background persistence |
| GitHub spec-kit, Addy Osmani agent-skills, official skill-creator | Do not install | Existing design/spec/process files suffice; no unreviewed installer |
| Superpowers | Reuse available skills | Loaded; wrapper exit 126 workaround is explicit Bash, not global chmod |
| frontend-design | Reuse existing skill | Loaded; original native design remains a later application gate |
| ui-ux-pro-max-skill, browser-use, humanizer, claude-seo, marketingskills | Do not install | Existing UI/browser skills cover bounded preview; marketing/SEO irrelevant to native rebuild; unexercised surfaces not health-tested |
| ponytail, i-have-adhd, find-skills/skills.sh, AI-engineering-from-scratch bootcamp, Observe, Security Sweep, One Skill, Cost Guardian, Claude Video, OmniRoute | Do not install; identity/source gaps retained | No canonical install-vetted identity or named need established; no guessing among similar names |
| stack/framework review, release-checklist, wiki-ingest, reference-hunt/reference-scan, make-vault, refactor-plan | Manual project procedures where already written; no plugin registration | Six existing `.claude/commands/` documents are portable files only; no wiki ingest/automatic hook claim |
| Context7 MCP | Reuse existing connection | Actual resolve/query succeeded; no duplicate server/key |
| GitHub MCP | Do not install | Native Git/GitHub tools and existing gh duplicate the capability |
| Playwright/browser MCP | Do not install | Existing in-app browser suffices for design previews; not an Android device-test substitute |
| Serena | Do not install | No new code-index runtime needed; license/source/runtime gaps retained |
| Brave, Tavily, Exa, Firecrawl, OmniSearch/mcp-omnisearch and its Kagi capabilities | Do not install | Existing search/fetch tools suffice; no accounts/credentials/paid registrations |
| Graphify/graphifyy | Not installed; approved manual fallback selected | `tools/code_map.py` provides a bounded lexical navigation map, explicitly not Graphify or a call graph |
| Embedded vault utility | Use tested local adaptation | 17 setup tests, fixture smoke test and real 18-note lint actually passed; original script preserved in ignored backups |
| Obsidian core: Canvas, Graph, Backlinks, Properties, Templates, Bases | Markdown-compatible files only | No Obsidian app installation or UI-health claim; source files remain usable without it |
| Dataview, Templater, Obsidian Git, Omnisearch | Do not install | No community code needed; not full-source/install-vetted |
| claude-conversation-extractor pattern | Do not install/run | History exposes excerpts, not full transcripts. No app database access or unsupported privacy bypass |
| MediaWiki API/export/dumps, Pandoc, mwparserfromhell, Crawl4AI | Do not install/ingest | One bounded official-doc pilot suffices; no mass crawl or wiki project approved |
| Source-repository docs, Javadoc/rustdoc/typedoc/pydoc | Existing source navigation only | No broad generated documentation or unnecessary language toolchain |
| Openverse, Wikimedia Commons, Unsplash, Pexels, Pixabay, Smithsonian, NASA, Europeana | Not used for setup | No asset ingestion; verify individual license before any later reuse |
| arXiv, Semantic Scholar, OpenAlex, Sourcegraph | Not used for setup | Official documentation and current source suffice; no accounts/mass collection |
| cloc/tokei | Do not install | Deterministic bounded inventory/map provides needed navigation |
| Existing build/test/lint commands and Git history | Reuse | Actual Java/D8/aapt2/version commands and baseline regressions executed |
| detekt, ktlint, SpotBugs, ArchUnit, jdeps | No new analyzer install | Kotlin migration not implemented; build/test existing Java first. Absence of jdeps is not claimed |
| clippy, cargo-udeps | Not installed by setup | Rust is an application measurement/build decision, not an approved setup dependency |
| ruff, mypy, vulture, radon | Do not install | Standard-library tests cover new bounded Python utility; no analyzer-absence claim |
| fallow audit/health, staticcheck, jscpd, Semgrep | Do not install | No new first-party JS/Go/security need established; vendored code alone is not justification |
| git, gh, Python, Node | Reuse installed tools | Actual version commands returned; GitHub authentication metadata is not a successful push/release |
| npm/npx/pip/uv | No installation or broad package action | No package installation needed; not every CLI was executed in this phase |
| Java/D8/aapt2/apksigner/API35 | Reuse verified executable/platform inputs | Actual version output and existing android.jar found; not proof of a Compose/NDK build |
| Gradle, Android NDK | Application build gate remains unresolved | Earlier Gradle native-platform load failure; CI previously supplies NDK. No new Compose readiness claim |
| Claude CLI, Docker, WSL, desktop Obsidian assumptions | Not prerequisites | AndroidHarness is the actual host; no desktop workaround or global installation |

## Project additions and validation

- `tools/code_map.py`, `tests/test_code_map.py`, generated `docs/setup/MANUAL_CODE_MAP.md/.json`.
- Actual test-first run failed because the generator did not exist; first implementation exposed same-line type references being omitted. Correction produced **7/7 passing tests**.
- `--write` and `--check` executed. Map: **26 Java nodes, 349 identifier references**, not proven calls or runtime dependencies.
- Three real navigation questions were answered with map lookup plus source verification: stale publication, legal confirmation and memory pressure. Initial pilot wrongly assumed type-reference lines contained method calls; corrected pilot succeeded. Measurements: `docs/setup/NAVIGATION_PILOT.json`.
- One official Compose semantics page was fetched and hash-pinned; raw HTML lives only in ignored `.setup/reference-cache/`. Original summary and provenance: `knowledge/`.
- Publication checks reproduced tracked-private-path leaks and non-atomic overwrite of an existing source archive. Narrow `tools/source-archive.py` guard/atomic-write fixes now pass **12/12 publication tests**; public project notes remain included and working-tree bytes remain excluded. No application code changed.
- Final combined checks: **42/42 setup tests**, disposable smoke, **18-note/0-problem lint**, map freshness and existing application regressions passed. Selected credential-marker scan covered 482 public text files with no selected matches; not a full security audit.

## Rollback and maintenance

No installation rollback is needed. Do not disable or uninstall pre-existing global plugins. Newly created project files can be removed only after user approval; prior nonsecret file versions are in `.setup/backups/20261201T125814Z/` and host file history. Inspect and verify hashes before any real restoration.

At verified source milestones run `python3 tools/code_map.py --write` then `--check`. Update context/handoff and prompt coverage. Re-fetch the official reference only when its topic/API is needed; record any new hash. Revisit a skipped integration only for a concrete need, complete source/license/runtime inspection and separate installation approval.
