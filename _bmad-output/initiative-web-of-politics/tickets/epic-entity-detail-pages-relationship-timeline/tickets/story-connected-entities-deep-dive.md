---
tracker_id: ""
id: 2
type: story
title: "Researchers expand an entity's connections on its detail page"
parent: "epic-entity-detail-pages-relationship-timeline"
covers: ["FR-11", "UX-DR1"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/EntityDetailsController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/EntityService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/EntityConnection.java", "frontend/src/pages/EntityDetailPage.tsx", "frontend/src/components/ConnectionGraph.tsx", "frontend/src/services/api.ts"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Researchers expand an entity's connections on its detail page

## Description

The entity detail page from story 1 grows its deep dive: a list of every connected
entity with relationship types, and — for companies — an expandable view showing
board-member connections, executives' family ties, other companies with shared board
seats, and party connections through memberships, rendered in a pan/zoom graph view.

## Requirements

- **FR-11 — Connections list:** WHEN a user views an entity detail page, the platform shall list the entities connected to it with the relationship type of each connection.
- **FR-11 — Company expansion:** WHEN a user views a company's detail page and expands its connections, the platform shall show board-member connections (individuals), executives' family ties, other companies with shared board seats, and political party connections through memberships.
- **UX-DR1 — Pan/zoom:** WHEN the expanded connections view renders a graph, the platform shall support smooth pan/zoom interactions.
- **Failure — No connections:** IF an entity has no connections, THEN the platform shall show an empty state ("No connections found") instead of a blank section.
- **INV-1 — Public information only:** the connections list and expanded views shall display only publicly disclosed information and shall not display private contact details.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the entity detail page core (story 1) profile surface.
- Depends on: story 1 (the detail page this deep dive hangs on).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-11 connections list | open a seeded company page | connected entities listed with relationship types | Live app UI check |
| FR-11 company expansion | expand a seeded company's connections | board members, family ties, shared seats, party connections shown | Live app UI check |
| UX-DR1 | pan/zoom the expanded view | smooth pan and zoom, labels readable | Live app UI check |
| Failure — none | open an entity with no connections | "No connections found" empty state | Automated test + live check |
| INV-1 | connections include individuals | no private contact details rendered | Live app UI check |

Verify: with the seed loaded, open a seeded company's detail page, expand
connections: board members and shared board seats appear, the view pans and zooms
smoothly; an entity with no connections shows the empty state.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-entity-detail-pages-relationship-timeline/epic-entity-detail-pages-relationship-timeline.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 4.1 Given/When/Then

## Notes

- Risk rationale: medium — extends an existing surface over seeded graph data; no external dependency.
