---
tracker_id: ""
type: epic
title: "Journalist Investigation Toolkit"
parent: "initiative-web-of-politics"
covers: ["FR-4", "FR-5", "FR-6", "FR-7", "FR-8", "FR-18", "FR-20", "FR-23", "UX-DR1", "UX-DR2", "UX-DR3", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: ["epic-citizen-explorer-foundation"]
refined: true
status: done
risk: medium
---

# Journalist Investigation Toolkit

## Description

Journalists and researchers get advanced graph exploration with pan/zoom, a historical timeline slider (2005–present), exports in multiple formats, entity-to-entity pathfinding, and advanced filtering — the tools to investigate a network and publish what they find.

## Outcome

A journalist can trace any connection in the network, slice it by time, and export snapshots and data in a publication-ready form.

## OKRs

None defined at this altitude; see the initiative's Notes.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.

## Requirements

Adopted from the parent initiative — the parent lines are this epic's only input, kept verbatim (no elicitation). Full Given/When/Then criteria live in `planning-artifacts/epics.md` Stories 2.1–2.7.

- **FR-4 — Advanced graph exploration:** WHEN a journalist opens the advanced graph exploration view, the platform shall show a pan/zoom network graph with entity-type filtering.
- **FR-5 — Timeline slider:** WHEN a journalist opens the advanced graph exploration view, the platform shall show a timeline slider for historical data visualization.
- **FR-6 — Graph snapshot export:** WHEN a journalist selects a graph snapshot export, the platform shall export the graph snapshot as JSON and GDV formats.
- **FR-7 — Relationship list download:** WHEN a journalist selects a relationship list download, the platform shall download the relationship list for articles or research purposes.
- **FR-18 — Pathfinding:** WHEN a journalist requests a path between two entities, the platform shall find relationships between the two entities within the chosen hop limit.
- **FR-20 — Entity-type filter:** WHEN a journalist opens the entity-type filter, the platform shall implement filter and search by entity type (companies, individuals, political parties).
- **FR-23 — Journalistic downloads:** WHEN a journalist selects a journalistic download, the platform shall enable download of graph snapshots or relationship lists for journalistic use.
- **FR-8 — Historical dataset export:** WHEN a journalist selects a historical dataset export, the platform shall export historical datasets for academic analysis. — *Parked: the 1.1 seed has no 2005 data or quarterly snapshots; see Notes.*
- **UX-DR1 — Pan/zoom:** WHEN connections exceed 10 on tablet or desktop, the platform shall support pan and zoom gestures, and clicking a node shall centre the view on that entity.
- **UX-DR2 — Minimal-click filtering:** WHEN a journalist opens the entity-type filter, the platform shall apply filtering with minimal clicks.
- **UX-DR3 — Timeline feedback:** WHEN the timeline slider changes the selected period, the platform shall provide clear visual feedback showing the selected period.
- **UX-DR4 — Responsive layout:** WHEN the viewport is below 768px, the platform shall adapt the advanced graph view to a mobile layout with touch-friendly controls.
- **Failure — Empty timeframe:** IF no connections are active during the selected timeframe, THEN the platform shall show "No connections found for this time period" with guidance to slide forward or backward or select a different year.
- **Failure — No path:** IF no path exists between two entities within the chosen hop limit, THEN the platform shall show "No paths found between [Source] and [Target] within [N] hops" with suggestions.
- **Failure — Export scope:** IF the journalist exports with filters applied, THEN the export shall include only the visible/filtered nodes and edges and shall state the filters applied.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1** | Advanced exploration view: multi-node pan/zoom graph + timeline slider on real seeded data (source Stories 2.1–2.2) | FR-4, FR-5, UX-DR1, UX-DR3, UX-DR4 | INV-1 | — |
| **2** | Export for publication: JSON/GDV snapshot, publication package, relationship CSV (source Stories 2.3–2.4) | FR-6, FR-7, FR-23, UX-DR4 | INV-1 | — |
| **3** | Pathfinding and advanced filtering: entity-to-entity paths + advanced filter panel (source Stories 2.6–2.7) | FR-18, FR-20, UX-DR1, UX-DR2, UX-DR4 | INV-1 | — |

## Done when

- Pan/zoom and the timeline slider work on real seeded data, on desktop and mobile (FR-4, FR-5, UX-DR1, UX-DR3).
- Graph snapshots (JSON/GDV), relationship lists (CSV), and historical datasets download with applied filters reflected (FR-6, FR-7, FR-8, FR-23).
- Pathfinding returns paths between any two entities within the chosen hop limit, or says none exist (FR-18).
- Advanced entity-type filtering works with minimal clicks (FR-20, UX-DR2).

## Boundaries

- Non-goal: community submissions and moderation — Epic 5.
- Non-goal: performance targets, GDPR machinery, and ingestion pipelines owned by Epic 6.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 2

## Notes

- Decision: 2026-12-28 — Epic 2 slices into three chunky stories, not one per source story: 2.1 folds source Stories 2.1–2.2 (graph + timeline are one exploration view), 2.2 folds 2.3–2.4 (export snapshot and relationship list are one download flow), 2.3 folds 2.6–2.7 (pathfinding and filtering are one investigation flow). Rejected: the seven-source-story cut — each pair verifies as one journey on its own, not as separate horizontal layers.
- Decision: 2026-12-28 — No `ux-epic` or `arch-epic` companion commissioned for this epic (stakes recorded as personal/internal, as Epic 1); the builder follows the source Given/When/Then for layout, colours, and states. Rejected: commissioning Sally or Winston before slicing.
- Parked: FR-8 historical-dataset archive (source Story 2.5) — the 1.1 seed has no 2005 data, quarterly entity snapshots, or cache/live distinction, so it cannot be verified on seeded data; it waits on Epic 6 ingestion. Owner: Sofia, at Epic 6 slicing.
- Parked: industry filter (source Story 2.7 "Industry" section) — no industry data exists in the seed; the advanced filter panel ships with type counts, Reset to All Types, and FROM-type highlighting only.
- Parked: journalist notes, export history, and >100-row background progress (source Stories 2.3–2.4) — deferred to a later refinement of the export story, not dropped.
- Open question: No success measures — `epics.md` defines no OKRs, so `Done when` checks have nothing to bind to; measured targets, if wanted, need John (`bmad-agent-pm`) in a fresh chat. Owner: Sofia.