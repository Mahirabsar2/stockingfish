# Classification and recognition implementation plan

> Execute directly in the existing `.worktrees/chess-club` release worktree. The user requested completion and GitHub delivery; ask-user approvals advanced by timeout. Do not change phone permissions. Use the executing-plans workflow.

## Files and responsibilities
- AnalysisStyle: exact ten-grade palette and reference dimensions.
- ClassificationRaster (new pure Java): scalable glow, border, destination fill and solid silhouette paint, shared with JVM pixel tests.
- ThemeTemplates / BoardRecognizer / BoardGeometry: source-resolution validated crop, one unknown painted square, observed theme silhouette; no arbitrary confidence reduction.
- GameTracker: one explicitly unknown square accepted only after unique legal matching from a confirmed position.
- OverlayCompositor / OverlayViews / OverlayService / ChessBotAccessibilityService: exact per-stamp alpha, opaque source masks, optional trusted window, memory-pressure policy.
- MemoryPolicy (new pure Java): distinguish Android UI-hidden callback from genuine memory pressure.
- MainActivity / strings / BoardPreview: opt-in exact-mode explanation, consistent grade indicators, square 8×8 preview.
- Tests and tools: regression fixtures and release version 3.2.0, code 30200.

## Tasks (RED / GREEN / verify)
1. Add independent literal palette assertions and pure pixel assertions for 192px reference and scaled effects. Watch old colors fail. Implement central palette and shared raster; verify destination-only fill, solid silhouette, glow outside and no extra colors.
2. Add crop-jitter regressions using real Neo/Neon sprites and source-resolution geometry. Watch unrefined jitter fail. Retain validated grid coordinates and align learning/inference to the same source crop. Verify green/purple/blue, both orientations, moved positions and temporary board highlights; unknown occlusion must still abstain.
3. Add single-unknown-square legal replay tests. Watch '?' rejected. Implement bounded matching only for confirmed history; reject bootstrap, multiple unknowns, ambiguous histories, illegal boards. Add overlay reconstruction tests with per-stamp alpha and opaque source marking. Verify new board content is never reconstructed from old captures.
4. Add memory callback policy tests distinguishing 20 (UI hidden) from 5/10/15 running pressure and 40/60/80 background pressure. Watch current behavior fail. Integrate policy and preserve acquisition on recoverable errors.
5. Wire raster and optional TYPE_ACCESSIBILITY_OVERLAY through the connected accessibility-service context. Keep normal .79-alpha fallback and explicit limitation. Do not enable accessibility or expand service capabilities. Use source silhouette only after confirmed theme recognition; if unavailable, show a clear status rather than invent artwork. Ensure disconnect returns to ordinary mode and cleans windows.
6. Update version, guides and tests. Run full JVM/Python, actual model/sprite fixtures and native-engine checks. Build unsigned locally and verify signing/build routes. Review actual diff.
7. Commit only intended files in release worktree; push without force. Follow successful GitHub Actions run, download actual two artifacts, verify certificate, archive bytes and exact source commit. Publish tagged 3.2.0 assets and verify public downloads. Never call device testing passed without evidence.

## Acceptance boundaries
Colors and proportions are exact in trusted mode. Ordinary Android overlay remains constrained by the OS alpha. No screenshot was attached, no crash log was obtained, and no physical endurance testing is assumed. Document those limits in release verification notes.
