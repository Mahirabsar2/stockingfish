---
type: module
status: active
created: 2026-12-01
updated: 2026-12-01
tags: [recognition/trust]
source: "src/dev/stockingfish/app/GameTracker.java; src/dev/stockingfish/app/SessionState.java; src/dev/stockingfish/app/LiveDisplayState.java; SETUP_SPEC.md"
---
# Recognition trust and stale guidance

## Observed baseline contracts

`GameTracker.observe` rejects non-finite or low confidence and commits only a unique legal match. It preserves history during uncertainty. This does not diagnose or fix the reported physical-device pause.

`SessionState.canPublish` checks active/practice state, generation and FEN identity. `LiveDisplayState` separates short move visibility from explicitly previous evaluation; repeated soft failures do not extend confirmation time.

## Required 4.0.0 behavior

- Confidence is per square/piece, not one optimistic board score.
- Retry locally and keep the last confirmed state; never invent hidden pieces or silently accept ambiguity.
- Changed or uncertain positions suppress current guidance and cancel/invalidate stale searches.
- Observe opponent moves for synchronization; show recommendations only for the user, whose color is at the bottom.
- Flips, resizing, crop shifts, Chess960 special moves and occlusion need explicit fixtures and legal-state validation.
- Obstructed-board recovery requires reliable information that uniquely determines the state. Otherwise abstain and explain recovery.

## Open evidence

The current “pieces uncertain” failure needs fresh capture/diagnostic evidence. Passing baseline JVM fixtures does not prove universal theme support, compositor correctness or TalkBack operation. The exact Classic and Deep Sea artwork must not be replaced by generic blue/Neo fixtures.

Related: [[Modules MOC]], [[Project baseline and native target]], [[Host and application evidence limits]].
