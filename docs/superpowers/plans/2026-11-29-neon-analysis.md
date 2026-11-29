# Neon analysis preview 3

## Brief and execution decision

The user requests autonomous implementation and delivery of a signed APK and
separate source archive through Mahirabsar2/stockingfish. Preserve native Android
capture, offline processing, practice-only consent and the existing signing key.
No Rust rewrite or automatic moves. Work in the existing release/chess-club
linked worktree. Two read-only delegates failed HTTP 403; execute and self-review
locally, report that independent review and physical capture remain unverified.

## Design

Replace the disabled arrow layer and SF floating panel with a non-touchable
square-highlight layer. Source square: outline only. Destination: same outline
and translucent fill. Map UCI squares in either orientation, subtract actual
overlay window screen origin, use the confirmed board rectangle without rounded
geometry. Best green, excellent lime, great gray-cyan, brilliant cyan, book and
other classes brown. These are local analysis labels, not Chess.com proprietary
Game Review grades. Do not fabricate brilliant/great/book without evidence.

Show a real black/white evaluation bar outside the detected board when space
permits, with White-perspective score and orientation-aware endpoints. No score
before verified analysis. No SF bubble or draggable panel. Use app/notification
controls for pause, theme learning and stop. Capture clean frames before vision;
never feed our own filled squares into the recognizer.

Use Stockfish.js 19.0.1 Lite C++ sources with USE_LITE_NET and its hash-verified
nn-61e7af4bb97d.nnue, compiled as native Android ARM64 PIE. At maximum strength,
Skill Level 20 and UCI_LimitStrength false apply to all analysis. Retain adjustable
strength and thinking time; do not claim a fixed maximum Elo.

Keep the club visual identity but prioritize a live status card, move/evaluation,
readiness, themed recognition controls, onboarding and a fifth Logs destination.
Logs are bounded local metadata only: no screenshots, private screen text or
automatic uploads. Explicit fresh-start/orientation confirmation enables automatic
session theme learning. Never silently infer arbitrary midgame FEN history.

Chess.com supports independently selected board/piece/background styles, custom
and temporary themes. Research cannot prove universal compatibility. Test actual
classic/blue fixtures plus locally downloaded real Neo/Neon pieces on green and
purple boards. Do not redistribute proprietary Chess.com artwork in the APK.

## Ordered implementation and proof

1. Add failing pure JVM square/palette/evaluation/log/quality tests and Android
   source contracts for no disabled layer, no SF chip, clean capture and tabs.
2. Implement AnalysisStyle/SessionLog, native square renderer and service wiring.
3. Integrate and verify actual Lite engine, multiple PVs and White-score parsing.
4. Make fresh-game theme learning reachable without the removed panel; add
   onboarding, Logs, score bar, live status and honest supported-theme guidance.
5. Run JVM, model/real-theme, native UCI, Android compile/sign and archive checks.
6. Bump preview version, commit/push exact source, verify two CI artifacts,
   publish direct APK/source release assets and verify uploaded asset metadata.
