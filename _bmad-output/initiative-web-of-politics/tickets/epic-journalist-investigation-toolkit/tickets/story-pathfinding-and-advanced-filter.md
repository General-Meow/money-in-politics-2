---
tracker_id: ""
id: 3
type: story
title: "Journalists trace paths and filter by entity type"
parent: "epic-journalist-investigation-toolkit"
covers: ["FR-18", "FR-20", "UX-DR1", "UX-DR2", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/GraphController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/GraphService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/RelationshipRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/RelationshipPath.java", "frontend/src/pages/GraphExplorationPage.tsx", "frontend/src/services/api.ts", "frontend/package.json"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: "medium"
---

# Journalists trace paths and filter by entity type

## Description

Main point: a journalist traces indirect connections between two entities and narrows the graph with an advanced entity-type filter.

- **Pathfinding:** enter a source and target (searchable as typed), set a hop limit; results list paths shortest first, and selecting a path highlights its entities and edges.
- **No path:** a zero-result search shows "No paths found between [Source] and [Target] within [N] hops" with suggestions.
- **Advanced filter:** a filter panel shows checkboxes with counts for each entity type, a prominent "Reset to All Types", and a "Show Connections FROM [Entity Type]" view; unchecking a type dims or hides those nodes and their connections.

## Requirements

- **FR-18 — Path search:** WHEN a journalist enters a source and target with a hop limit, the platform shall search for paths up to that limit and shall display each path with its sequence of entities and relationship types.
- **FR-18 — Order:** WHEN multiple paths exist, the platform shall display shorter paths first, with longer paths indented underneath.
- **FR-18 — Highlight:** WHEN a journalist selects a path, the platform shall highlight all entities and edges in that path.
- **FR-18 — No path:** IF no path exists within the chosen hop limit, THEN the platform shall show "No paths found between [Source] and [Target] within [N] hops" with suggestions.
- **FR-18 — Long path:** IF a path spans more than 6 hops, THEN the platform shall show a note that it is an indirect connection spanning multiple relationships.
- **FR-20 — Filter panel:** WHEN a journalist opens the entity-type filter, the platform shall show checkboxes for each entity type with counts of how many of each type are displayed and a prominent "Reset to All Types".
- **FR-20 — Filter applies:** WHEN a journalist unchecks entity types, the platform shall immediately update the graph to show only the selected types and shall hide connections to unselected types.
- **FR-20 — Reset:** WHEN a journalist selects "Reset to All Types", the platform shall restore the full view.
- **FR-20 — FROM view:** WHEN a journalist selects "Show Connections FROM [Entity Type]", the platform shall highlight only relationships originating from that entity type and shall dim incoming connections from other types.
- **UX-DR1 — Path navigation:** WHEN a path is selected, the platform shall centre the view on the highlighted path.
- **UX-DR2 — Minimal clicks:** WHEN a journalist opens the filter panel, the platform shall apply filtering with minimal clicks.
- **UX-DR4 — Mobile filter:** WHEN the viewport is below 768px, the platform shall show the filter as a scrollable tab bar with count badges and expandable sections.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the quick connection graph filter on the detail page (story 1.2); the exploration view (story 1) is the canvas this story searches and filters.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-18 (paths) | Enter source and target with hop limit 3 | Paths listed shortest first, with relationship types | Live app UI check |
| FR-18 (highlight) | Select a path | Entities and edges in the path highlighted | Live app UI check |
| FR-18 (no path) | Search within a limit with no path | "No paths found between [Source] and [Target] within [N] hops" + suggestions | Live app UI check |
| FR-20 (filter) | Uncheck a type | Graph updates immediately; unselected types hidden | Live app UI check |
| FR-20 (reset) | Reset to All Types | Full view restored | Live app UI check |
| FR-20 (FROM) | Select "Show Connections FROM" a type | Originating relationships highlighted, incoming dimmed | Live app UI check |
| UX-DR4 (mobile) | Viewport below 768px | Filter as scrollable tab bar with count badges | Live app UI check at mobile viewport |

Verify: with the seeded exploration view loaded, run a path search between two seeded entities within 3 hops and confirm shortest-first results; select a path and confirm highlighting; search with a hop limit of 1 between entities not directly connected and confirm the no-path message; uncheck an entity type and confirm the graph updates, then reset to All Types.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-journalist-investigation-toolkit/epic-journalist-investigation-toolkit.md, section Requirements
- ux criteria — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 2.6–2.7 Given/When/Then

## Notes

- Parked (epic Notes): the "Industry" filter section is deferred — no industry data exists in the seed; the panel ships with type counts, Reset to All Types, and FROM-type highlighting only.
- Risk reason (medium): path results depend on the seeded edge set — a donor→donation→recipient chain plus party affiliation; paths longer than 2 hops are limited on this seed, so verification uses the seeded graph honestly rather than inventing longer chains.
- Story 2.2 exports are client-side from live view state (graphExport.ts); pathfinding highlights should feed the same visible-edge state if exports are to capture them.
