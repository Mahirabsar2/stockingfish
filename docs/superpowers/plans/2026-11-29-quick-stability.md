# Priority stability update

User approved continuing immediately and requested delivery in about ten minutes. Implement inline without a Rust rewrite. Native Android remains responsible for capture and the floating window; bundle an animated offline HTML/CSS engine-control panel with a settings-only bridge.

1. Add regression tests for 100–5000 ms bounds, full-strength versus 1320–3190 Elo, persistent scan visibility, local-only WebView settings, and mobile board geometry with classic green and textured blue palettes.
2. Remove periodic overlay hiding; keep the panel visible when capture is paused. Keep the panel outside the recognized board and disable the captured arrow overlay to avoid feeding our annotations back into vision. Explain moving the panel away from pieces.
3. Add a browser allowlist to optional foreground metadata filtering; preserve practice consent and fail-closed classification/history confidence gates.
4. Add full-width board candidates, reuse a high-scoring prior, and apply small alignment variants. Do not claim the exact user images were classified: their original attachment bytes are unavailable in the workspace.
5. Wire Elo/full-strength and 0.1–5 second settings to real UCI options. Invalidate cached results when settings change. Add animated offline HTML/CSS controls with no network or navigation and accessible native range inputs.
6. Bump Preview version, run JVM/structural/geometry/UCI tests, compile and sign, commit and push. Verify Actions produces two artifacts and publish those exact files as direct GitHub Release assets. Never claim installed-device recognition testing without doing it.

Deferred: Rust JNI optimization, whole-application HTML redesign, custom classifier retraining, and physical screen capture validation. Android can stop a projection; persistent does not mean surviving revoked permission or process death.

## Resume amendment: explicit theme calibration

The clarification timed out on 2026-11-29. Proceed with the reversible recommended option, not an explicit user selection: finish native plus HTML/CSS and add optional theme calibration.

- Add a pure-Java `ThemeTemplates` classifier with tests. The user explicitly confirms an untouched standard starting position and orientation in the floating panel before labels are learned. Never silently label a midgame as the starting board.
- Keep templates in memory only for the capture session. No screenshots or cropped images are written. Relearn after restarting capture or changing piece sets. Template matching abstains on uncertain squares, and the existing legal-history/stability gates remain authoritative.
- Board recognition exposes geometry even when piece recognition fails, so the persistent panel can move clear before learning or classification. Reject frames obscured by the panel; never fill obscured squares.
- Add a visible Learn theme button and a native confirmation with White/Black orientation. Collect two stable frames before accepting a calibration; reject blank boards or non-starting occupancy. Keep automatic CNN recognition as the default when no calibration exists.
- Verify calibration with deterministic synthetic classic/neon palettes, flipped orientation, legal moves onto opposite-color squares, blank/unknown squares, and no stale learned state. Original user screenshot bytes are not available locally, so exact images and physical capture remain unverified.
- Fix significant review defects in stale search publication, model resource cleanup, and overlay occlusion only when reproduced. Run focused tests, compile/sign, inspect artifacts, publish source/APK to the existing repository and release.
