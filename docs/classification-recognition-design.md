# Exact classification rendering and recognition resilience

## Intent and scope
Implement the user's ten exact classification colors, proportional 8×8 geometry, solid recommended-piece recoloring, destination-only translucent fill, and neon square outlines. Preserve Full Stockfish 19 recommendations and independent maximum-strength Stockfish 19 Lite verification. Investigate the reported uncertainty/stall without claiming a device crash was reproduced.

## Evidence
The 3.1.0 palette uses different colors and six grades share brown. Highlight rendering clips to each square, draws no blur, uses alpha 0x30 rather than 30%, and adds white/dark outlines. Crop jitter of 1–2 pixels makes existing real Neo/Neon fixtures fail after theme calibration. Calibration and inference currently use a downsampled crop while published bounds are refined separately at source resolution. The service's onTrimMemory compares numeric levels with >=, so TRIM_MEMORY_UI_HIDDEN (20) is treated as running-low (10), although hiding an activity is not memory pressure. No device-wide crash logs or user screenshot are available.

## Approaches and selection
1. Keep the ordinary application overlay: simplest and retained as fallback, but Android 12+ touch-through opacity limits prevent a truly opaque visible piece color.
2. Add an optional trusted accessibility overlay: selected by the app's timeout recommendation, not an explicit user reply. This can render opaque colors and preserve touch-through. Accessibility stays opt-in and retains no content, gestures or screenshot capabilities.
3. Hide overlays for each frame: rejected because it reintroduces flashing.

The detailed design and direct implementation were also advanced through the ask-user timeout recommendation. Do not characterize those timeouts as explicit user consent or enable accessibility automatically.

## Rendering contract
Use the exact supplied ARGB palette centrally. At a reference cell of 192 px: border 3 px, primary outer blur 12 px, secondary blur 22 px at 45%, destination fill 30%. Scale every effect by cell/192; do not clamp to density or brighten/recolor the palette. Render source piece as a solid classification-colored silhouette obtained in memory from an observed theme. No piece glow, unrelated-square fill, white outlines, or board tint. Glow may extend outside the highlighted square; fill must be clipped inside it. The app-owned board preview must show 64 equal squares without cropping.

## Recognition and lifecycle
Use one validated source-resolution geometry for calibration, recognition and output. Retain a validated prior grid against subpixel/crop jitter; reacquire if its evidence fails or dimensions change. A known opaque piece overlay cannot be inverted. Mark its one source square unknown, never replace it with historical screenshot pixels. Legal replay may resolve that one unknown only from an already confirmed position when the observed remaining squares admit a unique legal state. Never bootstrap unknown squares or accept multiple unknown squares. Background/border alpha reconstruction remains generation-matched; record window alpha per stamp.

Correct memory callback handling: UI hidden is not memory pressure. Actual pressure clears temporary caches and cancels searches; do not kill the service solely because the activity was hidden. Preserve FEN on uncertainty and continue acquiring frames. Log specific calibration/read failures and actual memory events, without storing screenshots.

## Verification and delivery
Add failing tests first for exact palette/effect pixels, wildcard legal replay, crop jitter, theme colors and memory callback policy. Retain all existing legal-history, dual-engine, fixture and release checks. Build Android Java and DEX, verify signatures, run native engines, push the focused update to Mahirabsar2/stockingfish, and obtain a successful GitHub Actions build. Verify and publish separate signed APK and source-only ZIP against the exact built commit. Physical-device installation, accessibility composition, live Chess.com endurance and exact user screenshot compatibility remain unverified unless exercised.
