---
tracker_id: ""
id: 2
type: story
title: "Citizens see their MP's immediate connections"
parent: "epic-citizen-explorer-foundation"
covers: ["FR-3", "UX-DR1", "UX-DR2", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/GraphController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/GraphService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/RelationshipRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ConnectionGraphData.java", "frontend/src/pages/PoliticianDetailPage.tsx", "frontend/src/services/api.ts", "frontend/package.json"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: medium
---

# Citizens see their MP's immediate connections

## Description

Main point: on a politician's detail page, a citizen sees at a glance who that politician is connected to — donors, family ties, party — as a colour-coded graph with a legend, and can narrow the view by entity type.

- **Quick graph:** the politician sits at the centre with immediate connections as labelled nodes; relationship colours follow the source (family blue, donors green, party purple) with a visible legend.
- **Entity-type filter:** checkboxes for the entity types present in the graph; selecting types updates the graph immediately and the filter state persists for the session.
- **Devices:** desktop and tablet get pan/zoom; mobile gets a simplified centred view of the top-five connections with a "See all connections" control.

`d3` is already a frontend dependency (`frontend/package.json`); no new graph library is needed. The scaffolded `GraphController` / `GraphService` and the `ConnectionGraphData` DTO sketch the API surface.

## Requirements

- **FR-3 — Graph render:** WHEN a politician's detail page loads, the platform shall show the politician's name as the central node with immediate connections (top donors, family ties, party affiliation) as surrounding nodes.
- **FR-3 — Relationship labels:** the platform shall label each connection line with its relationship type.
- **FR-3 — Type colours:** the platform shall colour connections by relationship category — blue for family ties, green for donor relationships, purple for current party affiliation — with a visible legend.
- **FR-3 — Single type:** IF a politician has only one type of immediate connection, THEN the platform shall use that type's colour and the legend shall list only active relationship types.
- **FR-3 — Empty graph:** IF a politician has no connections, THEN the platform shall show a "No connections found" empty state with guidance text about data becoming available.
- **UX-DR1 — Pan/zoom:** WHEN connections exceed 10 on tablet or desktop, the platform shall support pan and zoom gestures, and clicking a node shall centre the view on that entity.
- **UX-DR2 — Filter options:** WHEN a citizen opens the entity-type filter, the platform shall offer checkboxes for the entity types present in the graph with "All Types" selected by default.
- **UX-DR2 — Filter applies:** WHEN a citizen selects entity types, the platform shall immediately update the graph to show only entities of the selected types and hide connections to unselected types.
- **UX-DR2 — Hide unavailable types:** IF certain entity types have no entities in the graph, THEN the platform shall hide those types from the filter options.
- **UX-DR2 — Session persistence:** the platform shall save the entity-type filter state for the session.
- **UX-DR4 — Mobile graph:** WHEN viewed below 768px, the platform shall show a simplified view with the politician centred, top-five connections as tappable icons (tooltip on long-press), and a "See all connections" control.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the timeline slider, exports, and pathfinding (Epic 2); voting overlays (Epic 3); entity detail pages (Epic 4). The graph widget stays a quick overview, not the advanced exploration view.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-3 (render) | Open a seeded politician with connections' detail page | Central politician node; surrounding connection nodes with type labels | Live app UI check |
| FR-3 (colours) | Connections of several types present | Blue/green/purple per category; legend visible | Live app UI check |
| FR-3 (single type) | Politician with only one connection type | One colour used; legend lists only active types | Live app UI check |
| FR-3 (empty) | Politician with no connections | "No connections found" empty state with guidance | Live app UI check |
| UX-DR1 (pan/zoom) | More than 10 connections, desktop viewport | Pan and zoom work; clicking a node centres the view | Live app UI check |
| UX-DR2 (filter) | Open filter, uncheck an entity type | Graph updates immediately; hidden types' connections disappear; unavailable types absent from options | Live app UI check |
| UX-DR2 (persistence) | Set filter, reload within the session | Filter state retained | Automated test at the filter state |
| UX-DR4 (mobile) | Detail page below 768px | Politician centred, top-five icons, "See all connections" control | Live app UI check at mobile viewport |

Verify: with the seed from story 1 loaded, open a seeded politician with connections: confirm the colour-coded graph and legend render; uncheck an entity type in the filter and watch the graph update immediately; shrink the viewport below 768px and confirm the top-five simplified view with "See all connections"; open a connection-less politician and confirm the empty state.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-citizen-explorer-foundation/epic-citizen-explorer-foundation.md, section Requirements
- ux criteria — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 1.3 and 1.4 Given/When/Then

## Notes

- Seam: source Story 1.3's "clicking a node navigates to that entity's detail page" is delivered by Epic 4 (FR-11); this story renders nodes and the centre-on-click behaviour only.
- Risk reason (medium): the visualisation layer; wrong colours, filters, or mobile view degrade usability but do not break the data path story 1 proves.
- Decision: 2026-12-28 — No mockups or DESIGN.md for this epic (stakes recorded in the epic Notes); the builder follows the source Given/When/Then for layout, colours, and states.
- Connection graph API: GET /api/politicians/{id}/connections returns all immediate connections (donors, family via FAMILY_TIE, party); filter persists in sessionStorage under connection-graph-filter:<id>; node clicks centre the view only (entity navigation is Epic 4).
