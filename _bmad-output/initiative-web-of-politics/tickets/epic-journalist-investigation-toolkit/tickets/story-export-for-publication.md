---
tracker_id: ""
id: 2
type: story
title: "Journalists export the graph and relationship lists for publication"
parent: "epic-journalist-investigation-toolkit"
covers: ["FR-6", "FR-7", "FR-23", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/GraphController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/GraphService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/GraphExport.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ExportPackage.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/RelationshipEdge.java", "frontend/src/pages/GraphExplorationPage.tsx", "frontend/src/services/api.ts", "frontend/package.json"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: "medium"
---

# Journalists export the graph and relationship lists for publication

## Description

Main point: a journalist takes the currently visible, filtered graph and exports it in publication-ready form — a JSON or GDV snapshot, a publication package, or a relationship list as CSV.

- **Snapshot:** JSON includes visible nodes, edges, positions from the current zoom/pan state, and export metadata (timestamp, filters applied); GDV produces a Graphviz DOT file with layout coordinates and edge labels.
- **Publication package:** PNG (1200×600 minimum), JSON data, CSV relationship list, and a README, with a metadata file stating timestamp, filters, and zoom level.
- **Relationship CSV:** source and target entity names, types, IDs, relationship type, and start/end dates.
- **Safety:** exports include only publicly disclosed information, a provenance statement, and a privacy notice in the README.

## Requirements

- **FR-6 — JSON export:** WHEN a journalist confirms a JSON export, the platform shall download a JSON file containing all visible nodes and edges, node positions from the current view state, and export metadata including timestamp and filter settings.
- **FR-6 — GDV export:** WHEN a journalist confirms a GDV export, the platform shall download a Graphviz DOT file containing graph structure, node styling, edge relationship labels, and layout coordinates.
- **FR-6 — Filter scope:** IF the journalist exports with filters applied, THEN the export shall include only the visible/filtered nodes and edges and shall state the filters applied.
- **FR-6 — Filename:** WHEN an export is confirmed, the platform shall name the file after the centre entity or export time and shall not overwrite previous exports.
- **FR-7 — Relationship CSV:** WHEN a journalist confirms a relationship download, the platform shall download a CSV containing source and target entity names, types, IDs, relationship type, and start/end dates.
- **FR-7 — Centre scope:** WHEN a journalist exports relationships for a centre entity, the platform shall include only relationships connected to that entity, including incoming and outgoing relationships.
- **FR-23 — Publication package:** WHEN a journalist selects "Export for Publication", the platform shall prepare a package containing a high-resolution PNG, a JSON data file, a CSV relationship list, and a README.
- **FR-23 — Publication safety:** WHEN a publication package is exported, the platform shall include only publicly disclosed information, a provenance statement, and a privacy notice.
- **UX-DR4 — Mobile export:** WHEN the viewport is below 768px, the platform shall keep the export controls touch-friendly and shall begin the download on completion.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the exploration view (story 1) and pathfinding (story 3); exports capture the view state, they do not alter it.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-6 (JSON) | Export as JSON with filters applied | JSON file with visible nodes, edges, view positions, timestamp and filter metadata | Live app UI check — download inspected |
| FR-6 (GDV) | Export as GDV | DOT file with structure, styling, edge labels, coordinates | Live app UI check — download inspected |
| FR-7 (CSV) | Download relationships for a centre entity | CSV with source/target, types, IDs, relationship type, dates | Live app UI check — download inspected |
| FR-23 (package) | Export for Publication | PNG + JSON + CSV + README in one package | Live app UI check |
| FR-23 (safety) | Export for Publication | No private contact details; provenance + privacy notice present | Live app UI check — package inspected |

Verify: with the seeded exploration view loaded, apply an entity-type filter, export as JSON and inspect that only filtered nodes appear; export as GDV and confirm the DOT file parses; download the publication package and confirm the four files; download the relationship CSV for a centre entity and confirm incoming and outgoing rows.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-journalist-investigation-toolkit/epic-journalist-investigation-toolkit.md, section Requirements
- ux criteria — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 2.3–2.4 Given/When/Then

## Notes

- Parked (epic Notes): journalist notes, export history, and >100-row background progress are deferred to a later refinement of this story.
- Risk reason (medium): a wrong filter scope silently exports the wrong network; the date and filter metadata in the file is what makes the export trustworthy.
