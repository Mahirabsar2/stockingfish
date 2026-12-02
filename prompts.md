# Stockingfish prompt and requirement record

Publication: the user permits project prompts/notes in the source archive after sensitive-data exclusion. No secrets or unrelated personal information belong here.

History limit: AndroidHarness exposes searches/snippets, not complete transcripts. This record preserves the currently available request and decisions; it does not claim every earlier chat was read or invent missing historical wording. Prior release evidence remains in project verification documents and host memory.

## Source provenance

- Master setup attachment: workspace-root `.harness/attachments/1201-160009-ec9020dc-CLAUDE_CODE_MASTER_SETUP (1) (1).md`; 557 lines, 62,353 bytes, SHA-256 `7349eac570948f7188631e26b76ade2956e672bec1025784db32d450488e49fe`, as recorded by the earlier approved inspection. The host attachment itself is not copied into public source.
- Setup decisions: `SETUP_SPEC.md`, `docs/setup/CANDIDATE_AUDIT.md`, `docs/setup/PHASE_B_RESULTS.md` and `INSTALL_LOG.md`.
- Current approval, 2026-12-01: “Approve minimal setup; existing tools, manual code map”. No new plugin/MCP/global changes.
- Current application request: Stockingfish 4.0.0 complete hybrid-native rebuild, not another cosmetic overlay update. The normalized requirements below are a faithful task record, not a verbatim historical transcript.

## P-400: Current application request, normalized without claiming implementation

### Product, architecture and delivery

- Rebuild the entire Android UI and experience creatively with design skills and usability inspiration from established chess apps, not copied branding/assets, repetitive cards, generic gradients or the old layout.
- Kotlin/Jetpack Compose primary UI, custom Canvas chessboard, C++ Stockfish through JNI; Rust where measurable recognition/state/synchronization performance or reliability justifies it. No extra languages/dependencies without technical reason.
- Launcher correction (December 2, 2026): keep the old Stockingfish logo artwork unchanged; use Android's rounded adaptive-icon masking, not a redesigned logo.
- Exactly two primary modes: Move Finder and Deep Game Analysis. Exactly two independent FULL Stockfish 19 engine processes; same verified build/NNUE/evaluation/full-strength policy, separate state/hash allocations. No Lite, third engine, external classification AI or classification delegated to Move Finder.
- Preserve history on separate `release/4.0.0`; modular source, documentation and repeated tests. Understand requirements and research first; ask when a genuine user decision is missing. Do not label complete until signed release APK is built and verified.
- Deliver successful GitHub Actions APK, separate matching source-only archive excluding APKs, actual test results and concise changelog, using existing release signing identity.

### Engine selection and resource policy

- Latest compatible strongest stable-compatible NCM-tracked Stockfish build; verify actual identity/version, supported UCI options and strongest compatible networks. No silent older/weaker substitution or fabricated absolute Elo.
- `UCI_LimitStrength=false`, `Skill Level=20` if supported; never use `UCI_Elo` to weaken. Baseline two stable CPU threads and 256 MB hash, adjustable to actual memory/hardware. Ponder off.
- Move Finder uses MultiPV 1 and configurable adaptive 0.5–2 second live thinking, normally about one second. No fixed depth target, maximum depth/seldepth, node, NPS or kNPS cap. Time budget is not a strength limit.
- Deep Analysis has an independent configurable longer budget. This later explicit requirement supersedes the earlier blanket two-second statement for post-game analysis. MultiPV 3 only when comparing alternatives. Avoid unnecessary simultaneous CPU/RAM use; remain responsive and stable under pressure.
- Recover from engine crashes; cancel or invalidate old searches immediately when confirmed position changes. Actual UCI output only; unavailable values explicitly unavailable.

### Move Finder output

- Confirm current board and side to move; maximum-strength unrestricted adaptive-depth search within time budget.
- Return strongest found move in SAN and UCI, evaluation, PV, depth, seldepth, nodes, NPS, kNPS and thinking time. No alternatives unless requested.
- Recommendations only for user's moves; user color is at bottom, White or Black. Observe opponent moves silently for synchronization, not opponent recommendations. Never publish uncertain/stale guidance.

### Deep Analysis pipeline and required output

- For every played move: analyze pre-move position/best move, actual played move/resulting position and opponent's strongest response; compare both outcomes from the mover's perspective. Include tactical opportunities, threats, sound sacrifices, defensive resources and missed advantages.
- Deep Analysis itself calculates Expected Points (EP) and assigns classifications inside its analysis pipeline using its own Stockfish evaluations/comparisons, not an independent classifier/engine/model.
- Identify actual supplied/detected rating, platform, time control, player color and availability. Never invent a rating or treat Chess.com/FIDE/Lichess/Other as automatically interchangeable. Display “Player rating: Not provided” when unavailable.
- EP = P(win) + 0.5 × P(draw), on [0,1]. EP loss = before minus after from the same mover's perspective; also report EP after best move. Distinguish estimated/rating-aware EP from actual engine evaluation. Proprietary Chess.com conversion is unavailable; clearly label approximations and uncertainty.
- Ordinary thresholds: Best at zero; Excellent up to 0.02; Good 0.02–0.05; Inaccuracy 0.05–0.10; Mistake 0.10–0.20; Blunder 0.20–1.00. Document a deterministic shared-boundary/tie policy. Never classify by centipawn loss alone.
- Ten labels: Brilliant (!!), Great (!), Best, Excellent, Good, Book, Inaccuracy (?!), Mistake (?), Miss, Blunder (??).
- Brilliant requires best/nearly best, meaningful sound piece sacrifice, tactical/positional justification, viable position and not unnecessary sacrifice in an already completely won position.
- Great requires exceptional outcome importance, only-good-move defense/tactic or a critical losing/equal/winning transition.
- Miss requires a meaningful winning opportunity created by the opponent's significant mistake, then failure to capitalize ending equal/worse; not an ordinary error renamed.
- Book requires a reliable recognized opening database/reference, not just early move number.
- Output every move's number/color/rating/system, played and best SAN/UCI, before/after mover-normalized evaluations, EP before/after/after best/loss, classification/reason, missed opportunity, best PV, opponent response and real depth/seldepth/nodes/NPS/kNPS/time. Explicitly mark unavailable values and unstable searches.

### Recognition, legal tracking and recovery

- Automatic board detection, perspective correction/calibration; confidence per square/piece. Support Chess.com board/piece themes, coordinates and animations; exact supplied Classic and Deep Sea remain required fixtures, not generic Neo/blue substitutes.
- Retry and locally recover when confidence drops; retain last confirmed legal state. Fix the reported indefinite “pieces uncertain” pause using evidence. Never invent hidden pieces or silently accept uncertain positions.
- Detect flipping, resize, cropping, position shifts and premoves. Maintain board/highlight alignment through orientation changes. Recover after missed frames, support undo/resynchronization and reject stale searches.
- Correct captures, all promotions, standard/Chess960 castling and en passant. Standard chess, Chess960/Fischer Random, custom FEN/starting positions, PGN import/export, replay and post-game analysis.
- Partially obstructed boards only when reliable information uniquely reconstructs the state. Otherwise abstain with clear recovery feedback. Never equate the all-theme goal with an untested guarantee.

### Evaluation and highlights

- Opaque readable evaluation bar showing current evaluation, predicted evaluation after recommended move, estimated EP gained/lost, candidate classification, mate-in-N and genuine depth/seldepth/NPS/kNPS (plus full requested statistics on detail surfaces).
- Unique, distinct best/played/brilliant/mistake/blunder/threat treatments; animated arrows with adjustable thickness and tactical styles, overlap avoidance, minimal mode and reduced motion.
- Preserve approved exact classification colors: Brilliant #25C3A3; Great #749ABF; Best #81B44A; Excellent #80B64B; Good #95B775; Book #D4A37D; Inaccuracy #F8C530; Mistake #FFA558; Miss #FE786A; Blunder #FB412E. Solid piece color, proportional 3px border/12px glow/22px 45% secondary glow at 192px cells, 30% destination-square-only fill; square 8×8 geometry. These prior decisions remain until changed by the user.

### Native UX and accessibility

- New navigation/screen hierarchy, board-first layout, professional original adaptive launcher icon compatible with Android rounded masks. Light, dark and AMOLED; intentional typography, spacing and restrained animations; responsive phones/tablets/orientation.
- Consistent native controls/dialogs/settings and real loading/empty/error/recovery states. Legacy HTML removed from primary UI.
- Screen Reader 2.0: piece identity/coordinate/turn, recommendation/classification, meaningful evaluation changes, deduplication, adjustable speed/verbosity, TalkBack/service support and clear uncertainty announcements.

### Persistence, privacy and diagnostics

- Room/SQLite games and analyses; DataStore preferences; persistent engine settings; structured local diagnostics, recognition confidence/recovery/performance events and sanitized JSON session exports.
- Database schema migrations, backups and local-by-default privacy controls. No unrelated personal data, unnecessary recordings or fabricated `.data` storage that merely looks professional. Real versioned data formats must be inspectable for debugging through consented sanitized exports.
- Explicit capture/accessibility consent and permitted practice/analysis use remain part of the app; no automatic enabling of Android settings.

### Verification matrix and critical priorities

- Repeat deterministic and manual tests for every move type, Chess960/castling, theme/piece sets, flips/resize/reposition, occlusion/failure/recovery/synchronization, crash/restart/cancel/stale prevention, known-position classifications, TalkBack, low memory, responsiveness/orientation, persistence/migrations, APK installation/startup/integrity.
- Document failed checks and fix release-blocking failures; never call unexecuted tests passing. Exact artwork/device coverage may require user evidence; mark unavailable rather than inventing.
- Priority: confirmed-position synchronization and fail-closed guidance; localized recovery; independent live/deep budgets; truthful statistics; cancellation; responsiveness; then visual polish. Within valid engine searches maximize genuine throughput/depth and move quality without caps or fabricated strength.

## Coverage discipline

`completed.md` contains only evidenced results. `uncompleted.md` contains unfinished work, not silent user-approved deferrals. Application design, implementation plan and evidence must map back to P-400 sections. The current setup does not implement P-400 merely by recording it.
