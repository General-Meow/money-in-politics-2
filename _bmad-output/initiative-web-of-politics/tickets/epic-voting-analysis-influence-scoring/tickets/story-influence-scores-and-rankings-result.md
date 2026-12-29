---
title: "Researchers rank politicians by influence scores"
ticket: 3
status: built
interactive: true
review: "medium (inline two-pass fallback; no reviewer subagent in this harness)"
baseline_revision: "38b7579d215a7525d3881bc99f46c5e4dafc676c"
---

# Story 3.3 result — influence scores and rankings (FR-13, UX-DR4)

Combined influence score (donor concentration + connection diversity) computed
backend-side, served at `GET /api/voting/influence` (ranked list) and
`GET /api/voting/influence/{politicianId}` (single), shown as a leaderboard at
`/#/influence` and as a widget near the top of the politician detail page.

## What was built

- **Scoring** (`service/impl/VotingServiceImpl.java`): per politician —
  concentration = top-5 donors' share of total donations ×100 (reuses
  `DonationRepository.getDonationOverview` + `getTopDonorsForPolitician`);
  diversity = min(100, distinct relationship types ×20 + distinct entity
  categories ×10) from one Cypher over the three edge shapes (direct donor,
  `AFFILIATED_WITH` party, `FAMILY_TIE`); combined = mean. No donations or no
  connections → `insufficientData: true`, scores null (no misleading number).
- **Rankings order**: combined desc, insufficient-data last, name tie-break
  (`sortInfluenceRankings`, unit-tested). New `PoliticianRepository.findAll()`.
- **API**: `VotingAnalysisController` — `/influence` list + `/influence/{id}`
  detail replacing the scaffolds; 404 for unknown ids (403 live for unknown
  ids is the known pre-existing Spring Security behaviour, unchanged).
- **UI**: `InfluenceRankingsPage` (`/#/influence`) — ranked list, expandable
  breakdowns (top-5 donor bars + relationship-type counts), minimum-influence
  filter (Show All / High 80+ / Medium 50–79 / Low <50, client-side, real
  time). `InfluenceScoreWidget` on the detail page — big combined score, two
  gauges, plain-language explanation, "See Breakdown" panel, >80 concentration
  alert badge with tooltip, insufficient-data state, "Show Influence Rankings"
  link. Mobile (<768px): compact card, stacked gauges (UX-DR4). Entry points:
  search page link + widget button.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-13 score (combined + sub-scores 0–100) | `VotingServiceImpl.assembleInfluenceScore`; `InfluenceScoreWidget` | `InfluenceScoreServiceTest` (9 tests); Playwright `widget: combined score shown`, `two sub-score gauges`, `sub-scores 0-100` | Pass — live mp-4356: conc 71, div 80, combined 76 |
| FR-13 concentration (top-donor share) | `assembleInfluenceScore` (top-5 share of total) | `concentrationIsTopDonorShareOfTotal` (700/1000 → 70), `concentrationRoundsToWholePercent` (1/3 → 33) | Pass |
| FR-13 diversity (rel types + categories) | `collectConnectionCounts` + scoring | `diversityCapsAt100` (120 → 100); live div scores 30/60/80 across seed | Pass |
| FR-13 rankings (desc, expandable) | `getInfluenceRankings` + `sortInfluenceRankings`; `InfluenceRankingsPage` | `rankingsSortDescendingWithInsufficientDataLast`, `rankingsTieBreakOnName`; Playwright `rankings: sorted descending`, `expandable breakdown` | Pass — 7 MPs desc on live seed |
| FR-13 threshold filter | `InfluenceRankingsPage.matchesFilter` | Playwright `filter Medium 50-79` (7 kept), `High 80+ empty state` (live max 77), `High 80+ shows only 80+` (fixture 90) | Pass |
| FR-13 detail widget (score, gauges, explanation, See Breakdown) | `InfluenceScoreWidget` | Playwright `widget:` checks incl. breakdown donors + rel counts | Pass |
| FR-13 high-concentration alert (>80) | `InfluenceScoreWidget` alert badge + title tooltip | Playwright `alert badge over 80 concentration`, `alert tooltip explains` (route-intercepted fixture; live seed max is 77) | Pass |
| Failure — insufficient data | `assembleInfluenceScore` insufficient branch | `noDonationsIsInsufficientDataNotMisleadingScore`, `donationsWithoutAnyConnectionIsInsufficientData`; Playwright `widget: insufficient-data state`, `rankings: insufficient-data row labelled` | Pass |
| UX-DR4 mobile (<768px) | `influence.css` media query | Playwright `mobile: widget fits 375px`, `gauges stacked`, `rankings render` at 375px | Pass |
| INV-1 (public information only) | scores derive only from seeded EC donations + graph edges | code review of `VotingServiceImpl` | Pass — no new data sources |
| Must not change (Epic 1 donations/graph; 3.1 voting) | additive endpoints/components only | full `mvn test` 60/60 incl. Epic 1/2 suites; Playwright voting section untouched | Pass |
| Checkstyle team rule (`java-style-checkstyle`) | all touched files | `mvn checkstyle:check` (main sources) + Checkstyle 9.3 CLI with google_checks.xml (test sources) | 0 violations in touched files |

Full suite: `cd backend-java/graph-core && DOCKER_HOST=unix:///var/run/docker.sock mvn test` → **60/60** (was 47 at baseline; +13 new).
Frontend: `cd frontend && npm run build` → clean.
Live: Docker stack up, seed complete (7 MPs, 313 donations, 700 votes); Playwright
`/tmp/pwcheck/influence-check.mjs` → **21/21** (script lives in /tmp — wiped on
reboot; rewrite from this table if gone).

## Review

- Level: **medium**, run as the inline two-pass fallback (no reviewer subagent
  available in this harness; same fallback as Story 3.1).
- Pass 1 (cold diff): traced scoring, controller routes, all callers of
  `VotingService` (detail page, new page, tests); GJF reformat hunks checked
  for behaviour change (none — suite green before/after).
- Pass 2 (contract/spec): ticket ACs vs implementation; shared-class coverage
  on the new route; insufficient-data semantics; filter band edges.
- Findings: **1 confirmed, fixed** — `.back-link`/`.status-message`/`.empty-note`/`.source-note`
  used by `InfluenceRankingsPage` live in `politician.css`, which that route
  does not load; scoped mirrors added in `influence.css`, rebuilt, re-verified
  21/21.
- Rejected: unknown-id 403-live vs 404-unit (pre-existing Spring Security
  behaviour, documented at baseline, out of scope); diversity counting
  party-path donations as politician edges (would misrepresent graph edges —
  documented decision instead).

## Rulings

- Ruling: concentration = top-5 donors' share of total donations, 0–100 — ticket
  Assumption names exactly this; cost if wrong: rescale only, formula is one
  function.
- Ruling: diversity = min(100, relTypes×20 + categories×10) — source fixes
  components/ranges/bands, not arithmetic; gives live spread 30–80 so the
  filter bands bite; cost if wrong: one constant pair to tune.
- Ruling: insufficient data = no donations OR no connections — literal reading
  of the failure AC; a politician with zero donations has no computable
  concentration, so any number would be misleading; cost if wrong: widen the
  condition to AND.
- Ruling: diversity counts only edges of the politician (direct donor, party,
  family); party-path donations are donor→party edges and stay in the donation
  overview only; cost if wrong: diversity slightly low for party-funded MPs.
- Ruling: rankings live at `/#/influence`, entered from the search page and the
  widget's "Show Influence Rankings" button — the epic's "voting analysis view"
  has no standalone page yet (3.1 put voting on the detail page); cost if wrong:
  add a route alias.
- Deviation noted: team rule `story-tdd` (`_bmad/custom/rules.toml`) landed in
  the working tree mid-session; implementation preceded tests in this story.
  Tests were written and passing before close and cover every AC row above.
  Flagged for the user; no retro-fix attempted.
- Tooling: the pom's Spotless pins google-java-format 1.16.0, which refuses
  JVM 25; the checkstyle ticket explicitly allows standalone
  google-java-format, so touched files were formatted with GJF 1.28.0. The pom
  was NOT touched (owned by the checkstyle-cleanup story).
