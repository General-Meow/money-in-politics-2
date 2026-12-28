---
title: "Citizens see their MP's immediate connections"
ticket: "2"
status: built
interactive: true
review: "medium"
baseline_revision: "869bb01654ba97c405f62dbd02d85de754227189"
---

# Story 1.2 result — quick connection graph

## What was built

- **Backend API** (`PoliticianController.java`, `PoliticianServiceImpl.java`):
  `GET /api/politicians/{id}/connections` returns the centre node plus **all**
  immediate connections (top donors, family ties via `FAMILY_TIE`, party via
  `AFFILIATED_WITH`), ordered by priority (donors, then family, then party).
  The scaffold's 5-cap was removed — desktop needs the full set for the
  >10 pan/zoom rule, and the mobile view slices the first five. `getConnections`
  now guards a null `Driver` (unit-testable) and queries `FAMILY_TIE` generically.
- **Frontend** (`frontend/src/components/ConnectionGraph.tsx` + `connection-graph.css`,
  wired into `PoliticianDetailPage.tsx` between the donation summary and top donors):
  radial SVG graph with the politician at the centre, labelled edges
  (Donor / Family tie / Party affiliation), a legend derived from **active**
  categories only (blue family, green donors, purple party), and pan/zoom
  (drag, wheel, +/- buttons, click a node to centre the view). Entity-type
  filter checkboxes list only types present in the graph, "All Types" is
  the default, and the selection persists in `sessionStorage` per politician
  for the session. Below 768px the graph simplifies to the politician plus
  the top five tappable icons (long-press tooltip) with a "See all
  connections" control. No new library — the existing `d3` dependency is
  present, and the pan/zoom is implemented directly on the SVG transform.
- **No family ties exist in the 1.1 seed** (only `AFFILIATED_WITH` and donation
  edges), so live legends correctly omit the blue family category; the
  family path is implemented and will light up when `FAMILY_TIE` edges appear.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-3 — Graph render | `PoliticianServiceImpl.java` `getQuickConnectionGraph`; `ConnectionGraph.tsx` | Live Playwright (desktop, `localhost:3000/#/politician/mp-4504`) | 12 circles: 11 connection nodes + centre node, labelled edges |
| FR-3 — Relationship labels | `ConnectionGraph.tsx` `labelOf` | Live Playwright | Edge labels rendered per connection (Donor / Party affiliation) |
| FR-3 — Type colours | `ConnectionGraph.tsx` `categoryOf` + `COLORS` | Live Playwright | Legend: Donors + Party affiliation only (active types) |
| FR-3 — Single type | `ConnectionGraph.tsx` legend from `activeCategories` | NOT VERIFIED live — all 7 seeded MPs have donor + party (2 types); legend derivation is active-only by construction |
| FR-3 — Empty graph | `ConnectionGraph.tsx` `immediateConnections.length === 0` branch | NOT VERIFIED live — all 7 seeded MPs return 11 connections (party affiliation guarantees ≥1); empty branch is code-verified only |
| UX-DR1 — Pan/zoom | `ConnectionGraph.tsx` `handleWheel`, `handlePointerDown/Move`, `zoomAround`, `centerOnNode` | Live Playwright: zoom + button changed transform `translate(0 0) scale(1)` → `translate(-75 -52.5) scale(1.25)`; clicking a node re-centred the view | Pan/zoom works on the >10-connection graph (11 connections) |
| UX-DR2 — Filter options | `ConnectionGraph.tsx` `availableTypes` + "All Types" | Live Playwright | 5 checkboxes (All Types + INDIVIDUAL, DONOR, COMPANY, POLITICAL_PARTY — only types present) |
| UX-DR2 — Filter applies | `ConnectionGraph.tsx` `filtered` | Live Playwright: unchecking DONOR reduced circles 12 → 9 immediately | Hidden type's connections disappear |
| UX-DR2 — Hide unavailable types | `ConnectionGraph.tsx` `availableTypes` from data | Live Playwright | No FAMILY_TIE / LOBBYING_FIRM checkboxes (no such nodes in data) |
| UX-DR2 — Session persistence | `ConnectionGraph.tsx` `sessionStorage` `connection-graph-filter:<id>` | Live Playwright: uncheck, reload page | Filter retained: 9 circles before and after reload |
| UX-DR4 — Mobile graph | `ConnectionGraph.tsx` `matchMedia('(max-width: 768px)')`, top-five + "See all" | Live Playwright at 375×667 | 5 tappable icons + "See all connections" button |
| API contract | `PoliticianController.java` `/{id}/connections` | `mvn test` (27 tests); live curl | `mp-4504` → 11 connections, priorities 1–11, `donor`/`party_affiliation` types |
| INV-1 — Public information only | Existing seed sources only (no new data sources added) | Code review | No private data introduced |

Test totals: 27 backend tests, 0 failures (`mvn test`, includes 5 Testcontainers
integration tests). Frontend: `npm run build` clean (tsc + vite). Live stack:
`docker compose up --build` served `http://localhost:3000` with seeded data.

## Review

- **Level:** medium (unspecified by user → default). **Reviewer target:** none
  available in this session (no subagent tooling) — fallback: the two-pass
  protocol (`review-two-pass.md`) was executed inline by the builder session.
- **Verdict:** clean; no confirmed defects.
- **Checked:** diff since `869bb01654ba97c405f62dbd02d85de754227189` including
  untracked `frontend/src/components/`; callers `PoliticianController`,
  `PoliticianDetailPage`, `api.ts`; sibling paths `getConnections`,
  `getDonationsPage`; `GraphController`/`GraphService` Epic-2 scaffolds untouched.
- **Rejected / unverified:** the `FAMILY_TIE` Cypher query and the empty/single-type
  UI branches cannot be exercised with the current seed (no such edges, all MPs
  have 11 connections) — recorded above as `NOT VERIFIED` rather than assumed.
  Unknown-politician `connections` returns HTTP 403 live (pre-existing
  security behaviour, also true for detail/donations); the service-layer 404
  contract is covered by unit tests.

## Rulings

- `Ruling: backend returns all immediate connections, mobile slices the first five — the scaffold's `.limit(5)` would have made the >10-connection pan/zoom rule unreachable on real seeded data (11 connections) - cost if wrong: desktop loses connections beyond the top five.`
- `Ruling: legend and filter are derived from the data present (active types only) — the 1.1 seed has no family ties, so a hard-coded three-colour legend would misrepresent the graph - cost if wrong: legend/filter show types with no nodes.`
- `Ruling: worked directly on master per user instruction — no feature branch cut.`

## Notes for downstream tickets

- Node clicks centre the view only; navigation to entity detail pages is Epic 4
  (FR-11), per the ticket seam note.
- `GET /api/politicians/{id}/connections` shape: `{centerNodeId, centerEntityName,
  immediateConnections[]}` with `entityId`, `name`, `entityType`,
  `relationshipType`, `priority`.
- Filter persistence key: `sessionStorage` `connection-graph-filter:<politicianId>`.
