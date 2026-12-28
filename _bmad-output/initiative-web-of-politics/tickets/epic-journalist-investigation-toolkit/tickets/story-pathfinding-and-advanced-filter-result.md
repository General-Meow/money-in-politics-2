---
title: "Journalists trace paths and filter by entity type"
ticket: "3"
status: built
interactive: true
review: "medium"
baseline_revision: "347200d"
---

# Story 2.3 result — pathfinding and advanced filtering

Built on `master` from baseline `347200d`. Verified against the real running app
(Docker Compose stack + Playwright, Chromium), not just unit tests.

## What was built

- **Backend** —
  - `dto/RelationshipPath.java` rewritten as a proper DTO: source/target
    names, hop limit, `totalEntitiesSearched`, suggestions, and paths ordered
    shortest first (nodes + typed/dated edges + effective hop count).
  - `service/GraphService` + `GraphServiceImpl`: `searchEntities` (name
    fragment across Politician/PoliticalParty/Donor, limit 10) and `findPaths`
    (variable-length Cypher to 2× the hop limit, then **donation collapsing** —
    a Donation node between two edges becomes one dated "donation" edge and
    does not count as a hop; duplicates removed; malformed trailing-donation
    paths dropped; 400/404 validation).
  - `controller/GraphController`: `/api/graph/pathfind` and new
    `/api/graph/entities/search` wired to the service.
  - Deleted the broken `RelationshipRepository` scaffold (incomplete
    package-private classes, no implementation, no callers).
- **Frontend** —
  - `ExploreGraph.tsx`: **Find Path panel** (Ctrl/Cmd+P shortcut), searchable
    source/target inputs, hop limit 1–10, results list shortest-first with
    longer paths indented, relationship types + dates per hop, ">6 hops"
    indirect-connection note, exact no-path message with suggestions and
    searched-entity stats; selecting a path highlights its nodes (amber ring)
    and edges (amber) and re-centres the view (UX-DR1).
  - **Advanced entity-type filter** (FR-20): checkbox pills with count badges,
    "Reset to All Types", "Show Connections FROM [type]" (originating edges
    emphasised, others dimmed); unchecked types hide their nodes and edges
    immediately — and exports capture the filtered view (consistent with the
    2.2 ruling). Centre node stays visible (dimmed) when its type is unchecked.
  - `explore-graph.css`: panels + mobile treatment (filter as horizontally
    scrollable tab bar, path inputs stacked, long names wrap).
  - `services/api.ts`: `searchEntities`, typed `findPathBetween` replace the
    `any` stubs; `EntitySearchResult` aligned to the backend's `label` field.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-18 path search | `GraphServiceImpl.findPaths` | `GraphServiceImplTest` (Testcontainers) + Playwright | PASS — 2-hop donor→donor path via politician, types + dates shown |
| FR-18 order | sort by hops then key | unit test + Playwright | PASS — shortest first |
| FR-18 highlight | selectedPath → amber ring/edges | Playwright | PASS — 2 amber edges, 3 ringed nodes, view re-centred |
| FR-18 no path | suggestions + stats | Playwright hop limit 1 | PASS — exact message "No paths found between … within 1 hops" + suggestions + "Searched 84 entities" |
| FR-18 >6 hops note | `explore-path-indirect` | — | NOT VERIFIED — seed's longest path is 4 hops; rendering path exercised by code review only |
| FR-20 filter panel | type pills + badges + reset | Playwright | PASS — badges 6,1,2,1,1; uncheck Company 11→5 circles; Reset restores 11 |
| FR-20 FROM view | fromType dimming | Playwright | PASS — 10 non-originating edges dimmed when FROM party selected |
| UX-DR1 path centring | selectPath centroid | Playwright | PASS — transform changes on selection |
| UX-DR2 minimal clicks | one checkbox per type, one reset | Playwright | PASS |
| UX-DR4 mobile | scrollable tab bar, stacked inputs, 44px controls | Playwright 375px | PASS — `overflow-x: auto` on tabs |
| INV-1 public info only | path/search return only seeded public records | Live API inspection | PASS |

Commands: `DOCKER_HOST=unix:///var/run/docker.sock mvn test` → **36/36** green
(GraphServiceImplTest 8, incl. 5 new pathfinding cases); `npm run build` clean;
Playwright `path-check.mjs` → **14/14** on the seeded stack, re-run fresh after
the review fixes; stack torn down with `docker compose down`.

## Review

- Level: **medium** (unspecified → default). Reviewer target: none available in
  this harness — ran inline as a documented fallback (two passes over the diff
  since baseline, including the deleted scaffold), not an independent reviewer.
- Verdict: clean after two fixes.
- Fixes applied: (1) trailing-donation malformed paths now dropped (`return
  null`) instead of partially trimmed into an inconsistent node/edge count;
  (2) duplicate collapsed paths de-duplicated by node-id key. Re-verified:
  36/36 tests, 14/14 live after rebuild.
- Rejected findings: none.
- Coverage: backend service/controller/DTO, both frontend panels, CSS, api.ts,
  and the deleted scaffold all reviewed; callers checked — no other consumer
  of the removed `RelationshipRepository`.

## Rulings

- **Ruling:** pathfinding runs server-side over the physical Neo4j graph with
  donation collapsing in Java, rather than modelling implicit donor→recipient
  edges — the physical graph is the source of truth and collapsing keeps hop
  counts honest to what a journalist means by "connected" — cost if wrong: a
  Cypher rewrite if implicit edges are ever seeded.
- **Ruling:** the centre node stays visible (dimmed) when its own type is
  unchecked — hiding the anchor would leave an unanchored canvas — cost if
  wrong: one conditional in the node render.

## Changed files

Backend: `dto/RelationshipPath.java`, `service/GraphService.java`,
`service/impl/GraphServiceImpl.java`, `controller/GraphController.java`,
`repository/RelationshipRepository.java` (deleted),
`service/GraphServiceImplTest.java`.
Frontend: `components/ExploreGraph.tsx`, `components/explore-graph.css`,
`services/api.ts`.
