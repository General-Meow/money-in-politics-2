---
title: "Citizens see how an MP votes, filterable by issue"
ticket: 1
status: built
interactive: true
review: "medium"
baseline_revision: "98e211d22b7e8df8332628f25519674077668b8c"
---

# Story 3.1 result — voting record from real Commons division votes

A citizen opens a seeded MP's detail page and sees how that MP voted in the
Commons: real division votes seeded from the Commons Votes API, in a table
that filters by issue/topic, with absence counts, on desktop and mobile.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| Seed — Real voting data | `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/CommonsVotesClient.java`, `seed/SeedLoader.java` (loadVotesForMp), `seed/SeedGraphRepository.java` (upsertVote, vote_id_unique constraint) | `SeedLoaderIntegrationTest` (stub server, real-format fixture) + live seed log | 700 votes seeded live (7 MPs × 100); every Vote node carries `source` = Commons Votes API + `fetchedAt`; re-run leaves graph counts unchanged |
| FR-9 — Voting record | `service/impl/VotingServiceImpl.java`, `components/VotingRecordSection.tsx` | Playwright `voting-check.mjs` on the live stack | Table renders 100 rows: division title, topic pill, outcome icon + label (✓/✗/⊘), date |
| FR-9 — Topic filter | `VotingRecordSection.tsx` (select of distinct topics) | Playwright | Selecting "Transport & Infrastructure" narrows the table to 10 rows, all of that topic |
| FR-9 — Absence count | `VotingRecordSection.tsx` (absence-note) | Playwright with route-intercepted fixture (live seed holds no absences — see Rulings) | Renders "Absent from 1 of 3 votes on this topic" |
| Failure — No voting data | `VotingRecordSection.tsx` (empty-note) | Playwright with route-intercepted fixture (every seeded MP has votes) | Renders "No voting records available for this politician." |
| UX-DR4 — Mobile table | `components/voting-record.css` (sticky thead, scroll wrapper) | Playwright at 375×667 | `thead th` computed `position: sticky`; wrapper `overflow-y: auto` with `scrollHeight > clientHeight`; icons present |
| INV-1 — Public information only | Commons Votes API (Open Parliament Licence); source note in `VotingRecordSection.tsx` | Live UI + seed log | "Source: Commons Votes API (Open Parliament Licence), fetched 28 Dec 2026." shown under the table |

Backend suite: `mvn test` 47/47 (was 36; +11: VoteTopicsTest ×3,
CommonsVotesClientParsingTest ×4, VotingControllerTest ×2,
SeedLoaderIntegrationTest +2). Frontend: `npm run build` clean. Live:
Playwright 16/16 on the seeded Docker stack.

## Review

- Level: `medium`. Reviewer target: none available in this harness — ran the
  two-pass protocol inline (documented fallback), spec-blind first pass then
  contract pass against the story ticket.
- Verdict: clean, zero confirmed findings. All changed files and key callers
  inspected (PoliticianDetailPage, api.ts consumers, SeedLoader callers,
  SeedGraphRepository constraints).
- Analysed and dismissed: unbounded pagination loop in `CommonsVotesClient` —
  the loop is bounded because `votes` grows by `items.size()` per page and
  exits at `maxVotes`; short/empty pages and non-200s break/throw.
- Coverage gap closed during review: the absence-count line and the empty
  state are AC cases the live seed cannot produce (no absences in 300 recent
  votes per MP; every MP has votes) — proven at the real UI seam with
  route-intercepted fixtures instead of left NOT VERIFIED.

## Rulings

- Ruling: seed the most recent 100 divisions per MP (`maxVotesPerMp`), paged
  25 at a time via `skip` — the API caps a page at 25 and one page is too
  thin for topic diversity and absence counts. Cost if wrong: config change
  only, seed is re-runnable.
- Ruling: a per-MP vote-fetch failure is logged and skipped rather than
  failing the whole seed — voting data is additive and must not lose the
  donation seed. Cost if wrong: silent partial votes, visible in the warn
  log and the `votes` counter.
- Ruling: `dataFetchedAt` is a `LocalDate` (day precision) parsed from the
  Cypher-stringified datetime, mirroring the donation overview — driver 5.16
  has no `Value.asInstant()`. Cost if wrong: none material (UI shows dates).
- Ruling: "Other" holds 54% of the recent seed's votes — accepted: the seven
  source topics are coarse and recent bills (defence, trade unions,
  constitutional) genuinely fit none; keyword rules avoid overfitting to this
  week's bill titles. Cost if wrong: filter feels sparse on some MPs.
- Ruling: `VotingRecordSection` is keyed by politician id so it remounts on
  navigation — found and fixed a stale open-state/stale-data bug during the
  live check. Cost if wrong: none (remount is the intended behaviour).

## Interface for downstream stories (3.2 / 3.3)

- Votes live as `(:Vote {id: "vote-<memberId>-<divisionId>", divisionId, title, topic, outcome, voteDate, source, fetchedAt})` linked `(Politician)-[:VOTED_IN]->(Vote)`; outcome is one of `AYE` / `NO` / `ABSENT`; `topic` classified at seed time by `VoteTopics`.
- `GET /api/voting/records/{politicianId}` returns `VotingRecordResponse {politicianId, politicianName, records[], topics[], total, dataFetchedAt}` (404 for unknown ids).
- Alignment (3.2) can join `Vote` to donations via the politician node; influence (3.3) reads `VOTED_IN` counts plus donation/connection aggregates.

## Changed files

- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/CommonsVotesClient.java` (new)
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/VoteTopics.java` (new)
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedProperties.java`
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedGraphRepository.java`
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedLoader.java`
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/VotingRecord.java`
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/VotingRecordResponse.java` (new)
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/VotingService.java`
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/impl/VotingServiceImpl.java` (new)
- `backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/VotingAnalysisController.java`
- `backend-java/graph-core/src/test/java/com/moneyinpolitics/webofpolitics/seed/VoteTopicsTest.java` (new)
- `backend-java/graph-core/src/test/java/com/moneyinpolitics/webofpolitics/seed/CommonsVotesClientParsingTest.java` (new)
- `backend-java/graph-core/src/test/java/com/moneyinpolitics/webofpolitics/seed/SeedLoaderIntegrationTest.java`
- `backend-java/graph-core/src/test/java/com/moneyinpolitics/webofpolitics/controller/VotingControllerTest.java` (new)
- `frontend/src/components/VotingRecordSection.tsx` (new)
- `frontend/src/components/voting-record.css` (new)
- `frontend/src/pages/PoliticianDetailPage.tsx`
- `frontend/src/services/api.ts`
