# Compose accessibility semantics — bounded official-document pilot

Source: https://developer.android.com/develop/ui/compose/accessibility/semantics
Source revision observed: last updated 2026-11-13 UTC.
Retrieved: 2026-12-01. Exact fetched HTML snapshot: SHA-256 `863ab5240b113e22afd7305a893119d8da3afc03b590bf6fec30481c5fa8d332`, 423,231 bytes.
License reference: https://developer.android.com/license — documentation is Apache-2.0 unless otherwise noted; branding is not licensed with it.

This is an original project summary, not a copied page or a version-pinned Compose dependency. Raw HTML is cached only in ignored `.setup/reference-cache/`. Retrieval metadata: `knowledge/compose-semantics.source.json`.

## Findings

Compose's accessibility/testing representation is separate from its drawn UI. Foundation/Material widgets provide useful defaults; low-level custom drawing requires explicit semantics. A Canvas alone does not expose the meaning of each selectable item. Merged and unmerged trees differ, and tests must select the intended tree.

## Proposed Stockingfish application

A chessboard must expose individual coordinates, piece identities, side to move, selection and permitted actions, not one board-wide label. Couple those nodes to the same immutable position/geometry snapshot used to draw the board. An uncertainty state must not announce a guessed piece. Use deduplicated meaningful announcements rather than repeated engine-info speech.

The design must include tests for all 64 cell nodes, orientation, uncertain squares and large text, followed by physical TalkBack exploration. The pilot proves documentation access and provenance only. It does not prove any Compose screen compiles, that a particular API version was selected, or that TalkBack passed.

No broader documentation ingestion or asset collection was performed by this pilot.
