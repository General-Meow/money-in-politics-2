---
title: "Journalists explore the network graph with pan, zoom and a timeline"
ticket: 1
status: built
baseline_revision: "59a8670bc65b1b40e13b14a07a0cc9d13f98082d"
---

# Story 2.1 result — advanced graph exploration (pan/zoom + timeline)

Built on `master` from baseline `59a8670`. Verified against the real running app
(Docker Compose stack + Playwright, Chromium), not just unit tests.

## What was built

- **Backend** — `GET /api/graph/explore/{centerNode}` implemented for real:
  - `model/GraphData.java` rewritten as a serialisable DTO (centre id/name, nodes
    `{id,label,entityType}`, edges `{source,target,relationshipType,startDate}`).
  - `service/GraphService.java` trimmed to `exploreGraph` (the scaffold's export/
    pathfinding/filter methods are re-added by Stories 2.2/2.3).
  - `service/impl/GraphServiceImpl.java` (new): centre lookup by id across
    Politician/PoliticalParty/Donor (404 unknown, 400 blank); donation edges
    donor→centre dated by `min(don.dateReceived)`; undated `AFFILIATED_WITH`
    party edge.
  - `controller/GraphController.java`: explore wired to the service; the
    scaffold's per-controller `@CrossOrigin(origins = "*")` removed — it
    conflicts with the app's credentials-enabled global CORS (same fix and
    rationale as `PoliticianController`). Other endpoints untouched (2.2/2.3).
- **Frontend** —
  - `components/ExploreGraph.tsx` (new) + `explore-graph.css`: search-to-load
    centre entity, SVG graph with pointer-drag pan, wheel + two-finger pinch
    zoom clamped 25–400% with a live `%` indicator, node click re-centres,
    timeline slider 2005–present with "Viewing data from: <year>", empty state
    "No connections found for this time period" + guidance.
  - `pages/GraphExplorationPage.tsx` rewritten on `ExploreGraph`;
    `pages/graph-exploration.css` refreshed; search page links to the view.
  - `services/api.ts`: `getExploreGraph` + types replace the `any` stub.
  - `vite.config.ts`: `base: './'` → `'/'`. **Pre-existing bug found while
    verifying**: relative base made direct navigation/refresh on any non-root
    route (`/graph/explore`, and equally `/politician/:id`) request assets from
    the route path, which nginx fell through to index.html — the app never
    booted on deep links. Story 1.2's live checks passed only because they
    entered at `/` and clicked through.

## Verification

Automated: `mvn test` **31/31 green** (new `GraphServiceImplTest` ×3 against
real Neo4j 5.20 Testcontainer — shape, dates, 404/400; new `GraphControllerTest`
×1 — response contract). `npm run build` clean.

Live (Playwright, 18/18 passed) against the seeded stack:

| Check | Result |
| --- | --- |
| Search-page link reaches the exploration view | PASS |
| Graph renders for seeded MP (Angela Rayner) — 11 circles | PASS |
| Zoom indicator starts at 100% | PASS |
| Wheel zoom in (→149%) and out | PASS |
| Zoom clamps at 400% and 25% | PASS |
| Drag pans (transform changes) | PASS |
| Node click re-centres view | PASS |
| Timeline to 2010 → empty state + exact message | PASS |
| 0 edges visible in 2010 / 2020; all 10 at present | PASS |
| Selected year shown near slider | PASS |
| Mobile (375px): graph renders, slider ≥32px, `touch-action: none` | PASS |

**NOT VERIFIED:**
- FR-4 ">50 connections render without lag" — the 1.1 seed's largest graph is
  37 nodes (Wes Streeting); pan/zoom mechanics verified, scale not.
- Mobile pinch-zoom gesture — implemented via pointer tracking (two-finger
  distance ratio) and `touch-action: none`, but Playwright cannot synthesise a
  true two-finger pinch; single-finger pan and tap-without-zoom logic covered
  by the pointer code path.

## Rulings

- **Ruling:** undated edges (party affiliation) are visible only at the slider's
  present position, not across historical years — the data records no start
  date, so showing them as active in 2010 would assert history it does not
  support, and the FR-5 empty state is otherwise unreachable on the seed —
  cost if wrong: one line in `visibleEdgeKeys` to always show undated edges.
- **Ruling:** `GraphService` scaffold trimmed to `exploreGraph`; export/
  pathfinding/filter methods return in Stories 2.2/2.3 — cost if wrong: none,
  they were unimplemented stubs.
- **Ruling:** fixed the pre-existing `vite base` deep-link bug inside this
  story's diff (it blocks verifying any Epic 2 route live) — cost if wrong:
  none; absolute base is the standard nginx-served SPA configuration.

## Changed files

Backend: `model/GraphData.java`, `service/GraphService.java`,
`service/impl/GraphServiceImpl.java` (new), `controller/GraphController.java`,
tests `GraphServiceImplTest.java` (new), `GraphControllerTest.java` (new).
Frontend: `components/ExploreGraph.tsx` (new), `components/explore-graph.css`
(new), `pages/GraphExplorationPage.tsx`, `pages/graph-exploration.css`,
`pages/PoliticianSearchPage.tsx`, `services/api.ts`, `vite.config.ts`.
