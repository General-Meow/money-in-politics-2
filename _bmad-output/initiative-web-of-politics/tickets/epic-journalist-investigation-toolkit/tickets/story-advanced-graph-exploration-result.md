---
title: "Journalists explore the network graph with pan, zoom and a timeline"
ticket: "1"
status: built
interactive: true
review: "medium"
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
    `onPointerCancel` cleanup, timeline slider 2005–present with "Viewing data
    from: <year>", empty state "No connections found for this time period" +
    guidance.
  - `pages/GraphExplorationPage.tsx` rewritten on `ExploreGraph`;
    `pages/graph-exploration.css` refreshed; search page links to the view.
  - `services/api.ts`: `getExploreGraph` + types replace the `any` stub.
  - `vite.config.ts`: `base: './'` → `'/'`. **Pre-existing bug found while
    verifying**: relative base made direct navigation/refresh on any non-root
    route (`/graph/explore`, and equally `/politician/:id`) request assets from
    the route path, which nginx fell through to index.html — the app never
    booted on deep links. Story 1.2's live checks passed only because they
    entered at `/` and clicked through. The app uses HashRouter, so the live
    route is `/#/graph/explore`.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-4 pan | `ExploreGraph.tsx` handlePointerMove | Playwright drag (18-check script) | PASS — transform translate changes on drag |
| FR-4 zoom bounds | `ExploreGraph.tsx` MIN_K/MAX_K, zoomAround | Playwright wheel ×30 in / ×60 out | PASS — indicator clamps at 400% and 25% |
| FR-4 zoom smoothness/labels | `explore-graph.css` paint-order stroke labels | Playwright + visual | PASS — labels readable at 25–400% |
| FR-4 node centre | `ExploreGraph.tsx` centerOnNode | Playwright node click | PASS — transform re-centres |
| FR-4 >50 connections perf | radial layout, single SVG | — | NOT VERIFIED — seed max is 37 nodes (Wes Streeting) |
| FR-5 timeline range | `ExploreGraph.tsx` TIMELINE_START_YEAR=2005 | Playwright slider min/max | PASS — 2005–2026 |
| FR-5 timeline filter | `visibleEdgeKeys` year filter | Playwright 2010/2020/present | PASS — 0 edges at 2010/2020, 10 at present |
| FR-5 selected date | `.explore-timeline label` | Playwright text check | PASS — "Viewing data from: 2026" |
| FR-5 empty timeframe | `.explore-empty` overlay | Playwright at 2010 | PASS — exact message + guidance |
| UX-DR1 pan/zoom | same as FR-4 rows | Playwright | PASS |
| UX-DR3 timeline feedback | edge set + label update | Playwright | PASS |
| UX-DR4 mobile | `touch-action: none`, pointer pinch, 2rem slider | Playwright 375px viewport | PASS — graph renders, slider 32px, touch-action none; true two-finger pinch NOT VERIFIED (Playwright cannot synthesise it) |
| INV-1 public info only | explore returns only seeded public register/parliament data | Live API response inspection | PASS |
| Failure 404/400 | `GraphServiceImpl` | `GraphServiceImplTest` (Testcontainers) | PASS — 31/31 `mvn test` green |

Commands: `DOCKER_HOST=unix:///var/run/docker.sock mvn test` → 31/31 green;
`npm run build` → clean; Playwright `check.mjs` → 18/18 on the seeded stack;
stack torn down with `docker compose down`.

## Review

- Level: **medium** (unspecified → default). Reviewer target: none available in
  this harness — ran inline as a documented fallback (two passes over the diff
  since baseline, including untracked files), not an independent reviewer.
- Verdict: clean after one fix.
- Fix applied: `ExploreGraph.tsx` — added `onPointerCancel` so an interrupted
  gesture cannot leave a stale pointer in the pan/pinch map (would corrupt
  subsequent single-finger pans). Re-verified: build clean, Playwright 18/18.
- Rejected findings: none.
- Coverage: all changed files reviewed; callers checked — no other consumer of
  the removed `exploreGraph` stub; `GraphController`'s other endpoints are
  untouched stubs owned by Stories 2.2/2.3.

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
