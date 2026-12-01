---
type: decision
status: active
created: 2026-12-01
updated: 2026-12-01
tags: [architecture/engines]
source: "CLAUDE.md; SETUP_SPEC.md; current Stockingfish 4.0.0 user requirements"
---
# Hybrid native and dual full engines

## Selected direction

Kotlin and Jetpack Compose own the primary Android UI; a custom Canvas owns the board. Stockfish remains native C++. Rust is not a Stockfish replacement or a reason to add languages; justify any module with measured performance or reliability benefit.

Two independent FULL Stockfish 19 processes must use the same verified compatible build, NNUE and full-strength policy, with separate process state and hash allocations. No Lite, strength limits, fabricated maximum Elo or third classifier engine.

- Move Finder: MultiPV 1; configurable 0.5–2 second live budget; no artificial depth, seldepth, node, NPS or kNPS caps.
- Deep Game Analysis: independently configurable longer budget; MultiPV 3 only for comparisons. Its pipeline evaluates before/after, normalizes to the mover, calculates Expected Points and assigns classifications internally.
- Use actual UCI capabilities and measurements. Do not claim exact proprietary Chess.com rating conversion or classification parity.
- Cancel or invalidate stale work when the confirmed position changes. Coordinate CPU/RAM usage without weakening either engine.

## Unresolved application gates

Verify NCM identity/provenance, supported UCI options, networks, process/JNI packaging and Android build compatibility before selecting the release engine. Memory and thermal behavior require device evidence.

Related: [[Decisions (ADRs) MOC]], [[Architecture MOC]], [[Project baseline and native target]], [[Recognition trust and stale guidance]].
