---
tracker_id: ""
id: 1
type: story
title: "Journalists reach any entity's detail page from the graph"
parent: "epic-entity-detail-pages-relationship-timeline"
covers: ["FR-11", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/EntityDetailsController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/EntityService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/EntityProfileRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/EntityProfile.java", "frontend/src/pages/EntityDetailPage.tsx", "frontend/src/services/api.ts", "frontend/src/components/ConnectionGraph.tsx"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Journalists reach any entity's detail page from the graph

## Description

Any connected entity — a company, lobbying firm, donor, or individual — gets a detail
page that a journalist can reach by following a link from a graph node or a
relationship list. The page shows who the entity is, what we know about it with
source attribution, and where it points outward. This is the entry surface for
Epic 4: the connections deep dive (story 2) and the relationship timeline (story 3)
hang off it.

## Requirements

- **FR-11 — Reachable:** WHEN a user follows a link from a graph node or a relationship list to a connected entity, the platform shall show that entity's detail page.
- **FR-11 — Profile:** WHEN the entity detail page loads, the platform shall show the entity's name, type badge (Company, Lobbying Firm, Individual, Donor, …), key identifying details, and a summary of its connections to politicians and other entities.
- **FR-11 — Attribution:** WHEN the page shows entity information, the platform shall show source attribution for the information displayed.
- **FR-11 — External links:** WHEN the entity has external resources (for example an official website), the platform shall show an external links section.
- **FR-11 — Breadcrumbs:** WHEN a user arrives at the entity page from a politician's page, the platform shall show a breadcrumb trail (Home → Politician → Entity).
- **INV-1 — Public information only:** the entity detail page shall display only publicly disclosed information and shall not display private contact details.
- **Failure — Unknown entity:** IF a requested entity does not exist, THEN the platform shall show a not-found state instead of a blank page.
- **UX-DR4 — Mobile:** WHEN the viewport is below 768px, the entity detail page shall adapt from desktop to mobile with touch-friendly controls.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the politician detail page's existing donation overview and connection graph (Epic 1).
- Out of scope (parked in the epic): "Share This Entity" exports and the Activity Feed.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-11 reachable | click a company/donor node in the quick graph or a relationship link | entity detail page loads for that entity | Live app UI check |
| FR-11 profile | page loads for a seeded company | name, type badge, key details, connections summary | Live app UI check |
| FR-11 attribution | page shows entity facts | source attribution visible | Live app UI check |
| FR-11 external links | entity has a website | external links section shows it | Live app UI check |
| FR-11 breadcrumbs | arrive from a politician page | breadcrumb trail shows Home → Politician → Entity | Live app UI check |
| INV-1 | entity has private contact data in source | no private contact details rendered | Live app UI check |
| Failure — unknown | request an entity id that does not exist | not-found state, no blank page | Automated test + live check |
| UX-DR4 | viewport < 768px | layout adapts, controls touch-friendly | Live app UI check at mobile viewport |

Verify: with the seed loaded, click a company node on a seeded politician's graph:
the entity detail page opens with name, type badge, attribution, and external links;
the breadcrumb shows the politician; an unknown entity id shows the not-found state;
at 375px the page adapts.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-entity-detail-pages-relationship-timeline/epic-entity-detail-pages-relationship-timeline.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 4.1 Given/When/Then (and Story 4.3 navigation criteria)

## Notes

- Risk rationale: medium — a new page surface over existing seeded entities; wrong output misinforms, but no external dependency.
- Assumption: entity profiles come from the seeded entity graph and `EntityProfileRepository`; the builder extends the existing scaffolding (`EntityDetailsController`, `EntityDetailPage.tsx`) rather than starting a new surface.
- EntityService.getEntityProfile backed by Neo4j (id-keyed lookup, entityType segment informational); getEntityConnections implemented; getRelationshipTimeline throws UnsupportedOperationException until story 4.3.
