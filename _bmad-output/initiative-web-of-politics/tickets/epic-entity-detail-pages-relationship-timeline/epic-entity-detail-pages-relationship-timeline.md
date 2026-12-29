---
tracker_id: ""
type: epic
title: "Entity Detail Pages & Relationship Timeline"
parent: "initiative-web-of-politics"
covers: ["FR-11", "FR-12", "UX-DR1", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: ["epic-citizen-explorer-foundation"]
refined: true
risk: low
---

# Entity Detail Pages & Relationship Timeline

## Description

Any connected entity — companies, lobbying firms, donors, individuals — gets a deep-dive detail page, and every relationship gets a timeline showing when it formed, persisted, or dissolved.

## Outcome

A journalist or researcher can follow any connection deeper into the network and see how it evolved over time.

## OKRs

None defined at this altitude; see the initiative's Notes.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.

## Requirements

Adopted from the parent initiative — the parent lines are this epic's only input, kept verbatim (no elicitation). Full Given/When/Then criteria live in `planning-artifacts/epics.md` Stories 4.1–4.3.

- **FR-11 — Entity detail pages:** WHEN a user follows a link from a graph node or a relationship list to a connected entity (company, lobbying firm, donor, individual), the platform shall show a detail page with the entity's profile, connected entities, source attribution, and external links.
- **FR-12 — Relationship timeline:** WHEN a user views an entity's connections over time, the platform shall show a relationship timeline of how each connection formed, persisted, and dissolved.
- **UX-DR1 — Pan/zoom:** WHEN a graph view renders connections, the platform shall support smooth pan/zoom interactions.
- **UX-DR4 — Responsive layout:** WHEN the viewport is below 768px, the entity detail pages and the relationship timeline shall adapt from desktop to mobile with touch-friendly controls.
- **Failure — Unknown entity:** IF a requested entity does not exist, THEN the platform shall show a not-found state instead of a blank page.
- **Failure — No connections:** IF an entity has no connections, THEN the platform shall show an empty state instead of a blank page.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1** | Entity detail page core — profile surface reachable from any graph node, with attribution, external links, and breadcrumbs (source Stories 4.1 + 4.3 navigation) | FR-11, UX-DR4 | INV-1 | — |
| **2** | Connected-entities deep dive — connections list with relationship types; company view expands board seats, family ties, shared seats, party connections (source Story 4.1) | FR-11, UX-DR1 | INV-1 | — |
| **3** | Relationship timeline — dated connections with type and date-range filters and pagination (source Story 4.2) | FR-12, UX-DR4 | INV-1 | — |

## Done when

- Entity detail pages show profile, connected entities, source attribution, and external links, reachable from any graph node (FR-11).
- Relationship timelines show start/end, duration, and filter by relationship type and date range (FR-12).

## Boundaries

- Non-goal: the entity graph exploration itself — Epic 2.
- Non-goal: community-sourced entity corrections — Epic 5.
- Non-goal: "Share This Entity" exports (email/PDF) and the Activity Feed (source Story 4.3) — parked; the activity feed needs Epic 5 moderation data. See Notes.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 4

## Notes

- Decision: 2026-12-29 — Epic 4 slices into three stories (approved by user): 4.1 entity detail page core; 4.2 connected-entities deep dive; 4.3 relationship timeline. Source Stories 4.1 and 4.3 fold into the first two — 4.3 is a supporting feature for FR-11 and its navigation verifies with the detail page. Rejected: one story per source story.
- Decision: 2026-12-29 — Sizing per the project story-size rules (`_bmad/custom/rules.toml`): no story may exceed medium; all three Epic 4 stories are sized medium.
- Decision: 2026-12-29 — No `ux-epic` or `arch-epic` companion commissioned (personal/internal stakes, consistent with Epics 1–3); the builder follows the source Given/When/Then for layout, colours, and states.
- Parked: "Share This Entity" exports (email, PDF) and the Activity Feed (source Story 4.3) — the feed needs Epic 5 moderation data; revisit after Epic 5 ships.