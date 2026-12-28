---
title: "Citizens find their MP and see who funds them, on real data"
ticket: "1"
status: built
interactive: true
review: "medium"
baseline_revision: "2a261bf51e46503400ae63f0fec365de26284f97"
---

# Story 1.1 result — seed, search and donations

## What was built

The official-UK-data → graph → UI pipeline now runs end to end from day one:

- **Seed loader** (`backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/`):
  resolves a configurable set of real MPs from the parliament.uk Members API
  (`ParliamentMembersClient`), loads registered donations from the Electoral
  Commission donations register (`EcDonationsClient`, CSV export endpoint),
  writes them to Neo4j with uniqueness constraints and MERGE-on-stable-key
  upserts (`SeedGraphRepository`), and links MPs to registered parties via
  `AFFILIATED_WITH` from the Members API party name (`SeedLoader`). Every
  record stores `source` and `fetchedAt`. Seeding is idempotent and
  re-runnable. The EC endpoint returns its complete result set regardless of
  any row-count parameter (verified live 2026-12-28), so the loader consumes
  rows most-recent-first and stops at `app.seed.donations-per-recipient`
  (default 60) per recipient — one request per recipient, source etiquette
  preserved (INV-2).
- **Backend API**: `PoliticianServiceImpl` + `Neo4jPoliticianRepository` +
  `Neo4jDonationRepository` implement search, detail and a paginated
  donations endpoint. Donation figures union two paths: direct
  `Donor→Donation→Politician` and party `Politician→AFFILIATED_WITH→Party←
  Donation←Donor` (UNION inside a `CALL {}` subquery — Neo4j 5 ends a query
  at `UNION`). Page size is clamped to the 10–20 contract; unknown
  politicians return 404. `GET /api/politicians/{id}/donations?page&size`
  serves the full list. `GET /health` is dependency-free.
- **Frontend**: search page with result cards (name, role, party,
  constituency/jurisdiction), a real empty state with guidance (replaces the
  old hidden div + `alert()`), and a detail page with the FR-2 summary
  (formatted total, unique donors, date range), top donors with entity-type
  badges and dates, "View all donations" with 15-per-page pagination, and a
  source note showing the real data fetch date. Mobile (<768px): search box
  on top, scrollable card list, summary above tappable donor cards, 44px
  touch targets.
- **Docker stack**: `docker-compose.yml` rebuilt to actually run —
  `docker/Dockerfile.backend` and `docker/Dockerfile.frontend` now build
  from the repo root, nginx (`docker/nginx.conf`) serves the React build and
  proxies `/api` and `/health` to the backend, Neo4j health-gates the
  backend, and the prod profile gets explicit service-name env vars.
  `docker compose up --build` then `http://localhost:3000`.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-1 — Seed load | `seed/SeedLoader.java:65`, `seed/SeedGraphRepository.java:32,115` | `SeedLoaderIntegrationTest.seedLoadsRealFormatRecordsWithSourceAttributionAndFetchDate` (Testcontainers Neo4j 5.20 + stub servers); live: `docker compose up --build` logs | 7/7 MPs resolved, 313 donations loaded; every politician and donation record has `source` + `fetchedAt` (graph query: 0 records missing either) |
| FR-1 — Donation recipients | `seed/SeedGraphRepository.java:115` (donor→donation→recipient edges), `SeedLoader.java:122,142` | Live graph query `MATCH (d:Donation)-[:TO_RECIPIENT]->(r)` | Recipients are parties (Labour Party, SNP, Liberal Democrats) and specific MPs (e.g. Wes Streeting 60, Angela Rayner 9) |
| FR-1 — Party attribution | `repository/impl/Neo4jDonationRepository.java:71` (UNION party path) | `SeedLoaderIntegrationTest.partyDonationsSurfaceInAffiliatedMpsOverviewWithoutDirectLink`; live: `GET /api/politicians/mp-4735` (Stephen Flynn, SNP) | Flynn's overview shows £2,778,270.77 / 32 donors from 60 SNP party donations + 1 direct donation, with no direct party link needed |
| FR-1 — Direct donations | Same UNION (direct path), `SeedLoader.java:122` | `SeedLoaderIntegrationTest.directDonationsAppearWithoutAnyPartyLink`; live UI check (desktop search → detail) | Wes Streeting overview: £3,044,424.79, 65 unique donors, 60 direct + 60 Labour party rows; direct rows render without party context |
| FR-1 — Search results | `service/impl/PoliticianServiceImpl.java:51`, `repository/impl/Neo4jPoliticianRepository.java:38` | `PoliticianControllerTest`, `PoliticianServiceImplTest`; live Playwright | `?query=Streeting` → name, role, current party, constituency/jurisdiction; case-insensitive partial name OR constituency match, LIMIT 25 |
| FR-1 — Result navigation | `frontend/src/pages/PoliticianSearchPage.tsx` (result card `Link`) | Playwright: click first result | URL becomes `/#/politician/mp-4504`, detail renders without a second search |
| FR-1 — Disambiguation | Result card renders constituency + jurisdiction (`PoliticianSearchPage.tsx:130-146`) | Playwright desktop check | "Ilford North (Westminster)" shown per result; multi-match queries list every match with its constituency |
| FR-1 — No match | `PoliticianSearchPage.tsx:113-122` | Playwright: search "zzqx nonsense string 98765" | "No politicians found." + guidance text (spelling/constituency hints, coverage note) — no `alert()` |
| FR-2 — Donation summary | `PoliticianDetailPage.tsx:170-196`, `Neo4jDonationRepository.java:71` | Playwright desktop + mobile checks | "Total received £3,044,424.79", "Unique donors 65", "Date range 10 Aug 2021 – 14 Oct 2026" |
| FR-2 — Top donors | `PoliticianDetailPage.tsx:205-235`, `Neo4jDonationRepository.java:104` (top 10 by amount, stable tie-break) | Playwright check | 10 donor cards: name, entity-type badge (INDIVIDUAL/COMPANY/POLITICAL_PARTY/DONOR), amount, last-donation date, raw EC donor status |
| FR-2 — Full list reveal | `PoliticianDetailPage.tsx:121,240` ("View all donations") | Playwright check | Full list expands: 15 rows rendered on demand |
| FR-2 — Pagination | `PoliticianServiceImpl.java:75` (clamp 10–20, default 15), `PoliticianDetailPage.tsx:290-306` | `PoliticianServiceImplTest`; Playwright | 120 donations → "Page 1 of 8 (120 donations)", Next loads page 2; size params clamped (tested 5→10, 50→20) |
| UX-DR4 — Search on mobile | `politician.css:524+` (<768px rules), global 44px rule in `index.css` | Playwright 375×667 mobile context | Search form above results; result cards 118px tall (≥44px); scrollable card list |
| UX-DR4 — Summary on mobile | Source order: summary section precedes donors (`PoliticianDetailPage.tsx:170` vs `205`) | Playwright mobile context | Summary y=194 above donors y=618; donor cards 146px tall, stretched-link tappable |
| INV-1 (public info only) | Seed sources: parliament.uk Members API, EC public register | Source review of `seed/` clients | Only official public endpoints contacted; no private data |
| INV-2 (source etiquette) | One request per recipient, most-recent-first early stop (`SeedLoader.java:122-160`); source + fetchedAt per record; fetch date shown in UI | Live seed run logs; graph queries; Playwright source-note check | 10 HTTP requests per seed run (7 MPs + 3 parties); "fetched 28 Dec 2026" shown; re-run safe |
| Re-runnability (high-risk check) | MERGE on stable keys + uniqueness constraints (`SeedGraphRepository.java:32`) | `docker compose restart backend` then graph count | 313 donations → re-seed → still 313, 313 unique ECRefs, zero duplicates |
| Ticket Verify (docker-compose up) | `docker-compose.yml`, `docker/Dockerfile.backend`, `docker/Dockerfile.frontend`, `docker/nginx.conf` | `docker compose up -d --build`; curl + Playwright against `localhost:3000` | Full stack healthy; nginx proxies `/api` and `/health`; 16/16 Playwright checks pass (screenshots in `evidence/story-1.1/`) |

Test totals: 24 backend tests, 0 failures (`mvn test`, includes 5 Testcontainers
integration tests against real Neo4j 5.20 + stub parliament.uk/EC servers).
Frontend: `npm run build` clean (tsc + vite). No `NOT VERIFIED` items — every
promised check ran locally.

## Review

- **Level:** medium (unspecified by user → default). **Reviewer target:** none
  available in this session (no subagent tooling) — fallback: the two-pass
  protocol (`review-two-pass.md`) was executed inline by the builder session,
  as noted per `review-medium.md`.
- **Verdict:** clean after three fixed findings; no open defects.
- **Findings fixed:**
  1. Top-donors ordering was non-deterministic for equal amounts — added
     `donorId ASC` tie-break (`Neo4jDonationRepository.java:103`).
  2. Source note mislabelled the first *donation* date as the data *fetch*
     date — exposed the real per-record fetch timestamp end-to-end
     (`dataFetchedAt`: Cypher → `DonationOverview` → `PoliticianDetail` → UI).
  3. Request races: a slow earlier search/donations response could overwrite
     newer results — added request-sequence guards in both pages; popular
     chips disabled while loading; removed unused `useNavigate` import.
- **Checked, no defect:** ecRef uniqueness vs mutually exclusive loader
  filters (313/313 unique refs observed live); MERGE idempotency (re-run
  verified); pagination clamping and empty-page guard; case-insensitive
  search with LIMIT; null-date handling in union rows; nginx proxy paths;
  compose env wiring (`bolt://${NEO4J_URI}` template vs `SPRING_NEO4J_URI`
  override); CORS `allowedOriginPatterns` + credentials combination.
- **Coverage gaps:** none — all changed files and key callers inspected.
- **Rejected findings:** none.

## Rulings

- `Ruling: seed window capped at 60 most-recent donations per recipient - the EC CSV endpoint ignores row-limit parameters and returns its complete result set (23,295 rows for "Labour Party"), and fetching whole registers on every startup would breach INV-2 source etiquette - cost if wrong: summary totals reflect the seeded recent window, not the full register lifetime; raising app.seed.donations-per-recipient widens the window without code changes.`
- `Ruling: party default name "Scottish National Party (SNP)" - the register's RegulatedEntityName includes the abbreviation, and the exact-name filter loaded 0 rows without it - cost if wrong: none, display name only; affiliation matching normalises away the parenthetical.`
- `Ruling: worked directly on master per user instruction ("2, work directly on master") - no feature branch cut.`

## Notes for downstream tickets

- Donor entity links: `/entity/<entityType lowercase>/<donorId>` — Epic 4
  (entity detail pages) implements the target; this story renders entries
  and links only (ticket seam note).
- Donations API: `GET /api/politicians/{id}/donations?page&size` — page size
  clamped to 10–20 (default 15); `total`/`totalPages` included for
  pagination UIs.
- Seed window: `app.seed.donations-per-recipient` (default 60) most-recent
  donations per recipient; MP list and parties configurable via `app.seed.*`
  in `application-dev.properties`.
- `GET /health` is dependency-free (no Neo4j/Redis/Postgres) — safe for
  container healthchecks.

## How to run

```bash
docker compose up --build        # http://localhost:3000 (nginx proxies /api)
docker compose logs backend      # watch the seed run
docker compose down -v           # reset the graph
```

Backend-only dev: `mvn spring-boot:run -Dspring-boot.run.profiles=dev` with
Neo4j on `localhost:7687` (see `application-dev.properties` for `app.seed.*`).