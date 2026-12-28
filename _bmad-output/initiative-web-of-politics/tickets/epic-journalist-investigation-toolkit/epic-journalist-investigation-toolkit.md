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
refined: false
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