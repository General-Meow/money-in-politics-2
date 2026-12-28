---
tracker_id: ""
id: 1
type: story
title: "Citizens see how an MP votes, filterable by issue"
parent: "epic-voting-analysis-influence-scoring"
covers: ["FR-9", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedLoader.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedGraphRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/ParliamentMembersClient.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/VotingAnalysisController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/VotingRecord.java", "frontend/src/pages/PoliticianDetailPage.tsx", "frontend/src/services/api.ts"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: high
---

# Citizens see how an MP votes, filterable by issue

## Description

A citizen opens a politician's detail page and sees how that politician voted in
the Commons: real division votes seeded from the Commons Votes API, shown in a
table (bill, issue/topic, outcome, date) that filters by topic, with absences
counted. This story proves the riskiest path in the epic — official vote data
in, readable table out — on real seeded data, desktop and mobile.

## Requirements

- **Seed — Real voting data:** WHEN the seed loader runs, the platform shall import voting records for seeded MPs from the Commons Votes API (`https://commonsvotes-api.parliament.uk`, `/data/divisions.json/membervoting`), storing source attribution and fetch date per record, and shall be re-runnable without duplicates.
- **FR-9 — Voting record:** WHEN a citizen opens a politician's voting record, the platform shall show a table with bill/act name, issue/topic category, vote outcome (Yes/No/Absent), and vote date for each division.
- **FR-9 — Topic filter:** WHEN a citizen selects an issue/topic in the filter, the platform shall show only votes on that topic.
- **FR-9 — Absence count:** WHEN a politician was absent from votes on a topic, the platform shall show "Absent from X of Y votes on this topic".
- **Failure — No voting data:** IF a politician has no voting records, THEN the platform shall show "No voting records available for this politician" instead of an empty table.
- **UX-DR4 — Mobile table:** WHEN the viewport is below 768px and the table has more than 10 rows, the platform shall keep the header fixed while rows scroll vertically and shall show outcomes as icons (✓/✗/⊘).

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only — division votes are public record under the Open Parliament Licence)
- Must not change: the politician detail page's existing donation overview and connection graph (Epic 1).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| Seed | seed loader against stub-server fixture in the real API format | records stored with source + fetch date; re-run adds none | Automated test at the seed-loader seam |
| FR-9 table | seeded MP with divisions | table rows with bill, topic, outcome, date | Live app UI check |
| FR-9 filter | select a topic | table shows only that topic | Live app UI check |
| FR-9 absences | MP absent from some votes | "Absent from X of Y votes on this topic" | Live app UI check |
| Failure | MP with no divisions | empty-state message | Automated test + live check |
| UX-DR4 | viewport < 768px, >10 rows | fixed header, scrollable rows, icon outcomes | Live app UI check at mobile viewport |

Verify: with the seed loaded, open a seeded MP's voting record on the live app:
the table lists real division votes; selecting a topic filters them; an MP
without divisions shows the empty message; at 375px the header stays fixed.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/epic-voting-analysis-influence-scoring.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 3.1 Given/When/Then
- api — https://commonsvotes-api.parliament.uk/swagger/docs/v1 (Commons Votes API, `/data/divisions.json/membervoting`)

## Notes

- Assumption: the seeded `mp-<number>` ids match the Parliament `memberId` the membervoting endpoint expects; the builder verifies against the live API at build time (25-per-page cap; paginate as needed) and records NOT VERIFIED for the live seed if unreachable.
- Assumption: the API publishes no issue/topic categories; the builder maps division titles to the seven source topics (Taxation & Finance, Environment & Climate Change, Education & Skills, Health & Social Care, Housing & Planning, Transport & Infrastructure, Justice & Home Affairs) by keyword rule, showing unmapped votes under "Other"; the filter lists the seven topics plus Other when present.
