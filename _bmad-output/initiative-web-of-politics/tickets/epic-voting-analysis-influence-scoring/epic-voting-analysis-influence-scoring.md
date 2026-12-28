---
tracker_id: ""
type: epic
title: "Voting Analysis & Influence Scoring"
parent: "initiative-web-of-politics"
covers: ["FR-9", "FR-10", "FR-13", "FR-21", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: ["epic-citizen-explorer-foundation"]
refined: true
risk: medium
---

# Voting Analysis & Influence Scoring

## Description

Users can compare politicians' votes across issues and topics, see donor alignment percentages with the 80% threshold highlighted, and rank politicians by influence scores built from donor concentration and connection diversity.

## Outcome

A citizen or researcher can see how a politician votes, how those votes align with their donors, and which politicians the network concentrates influence in.

## OKRs

None defined at this altitude; see the initiative's Notes.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.

## Requirements

Adopted from the parent initiative — the parent lines are this epic's only input, kept verbatim (no elicitation). Full Given/When/Then criteria live in `planning-artifacts/epics.md` Stories 3.1–3.4.

- **FR-9 — Voting analysis:** WHEN a citizen opens a politician's voting record, the platform shall provide voting analysis tools to compare politicians' votes across issues and topics.
- **FR-10 — Donor alignment:** WHEN a citizen views a politician's voting record, the platform shall display donor alignment percentages for voting records, highlighting alignment at the 80% threshold.
- **FR-13 — Influence scores:** WHEN a citizen views the influence rankings or a politician's detail page, the platform shall calculate and display influence scores ranking politicians by donor concentration and connection diversity.
- **FR-21 — Voting pattern comparison:** WHEN a citizen selects politicians to compare, the platform shall provide the ability to compare voting patterns across politicians.
- **UX-DR4 — Responsive layout:** WHEN the viewport is below 768px, the voting record, alignment, comparison, and influence views shall adapt from desktop to mobile with touch-friendly controls.
- **Seed — Real voting data:** WHEN the seed loader runs, the platform shall import voting records for seeded MPs from the Commons Votes API (commonsvotes-api.parliament.uk), storing source attribution and fetch date, re-runnable without duplicates.
- **Failure — No voting data:** IF a politician has no voting records, THEN the platform shall show "No voting records available for this politician" instead of an empty table or a misleading alignment score.
- **Failure — Comparison selection:** IF fewer than 2 politicians are selected for comparison, THEN the platform shall prompt for more selections and not render the matrix.
- **Failure — Insufficient influence data:** IF a politician has no donations or connections, THEN the platform shall show the influence widget as insufficient-data rather than a misleading score.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1** | Real voting data seeded from the Commons Votes API + voting-record view with topic filter on the detail page (source Story 3.1) | FR-9, UX-DR4 | INV-1 | — |
| **2** | Donor alignment analysis + voting-pattern comparison (source Stories 3.2–3.3) | FR-10, FR-21, FR-9, UX-DR4 | INV-1 | — |
| **3** | Influence scores: rankings leaderboard + detail-page widget (source Story 3.4) | FR-13, UX-DR4 | INV-1 | — |

## Done when

- Voting records come from the real Commons Votes API seed with source attribution, and render filterable by issue/topic on desktop and mobile (FR-9, UX-DR4).
- Up to 5 politicians compare side by side with divergent votes highlighted (FR-9, FR-21).
- Donor alignment percentages display with the 80% high-alignment highlight (FR-10).
- Influence scores (donor concentration + connection diversity) rank politicians and appear on detail pages (FR-13).

## Boundaries

- Non-goal: voting data source integration beyond what the seed and Epic 6's pipelines provide.
- Non-goal: export of voting comparisons — Epic 2's export tools apply.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 3

## Notes

- Decision: 2026-12-28 — Epic 3 slices into three chunky stories (approved by user): 3.1 seeds real voting data and ships the voting-record view; 3.2 folds source Stories 3.2–3.3 (alignment and comparison are one vote-vs-donors/patrons analysis layer); 3.3 ships influence scores. Rejected: one story per source story — alignment and comparison verify together on the same seeded data.
- Decision: 2026-12-28 — Voting data is seeded from the Commons Votes API (`https://commonsvotes-api.parliament.uk`, `/data/divisions.json/membervoting`, no auth, Open Parliament Licence, Commons divisions from 2016) in story 3.1, following the 1.1 client pattern (stub-server fixture tests, source attribution, re-runnable MERGE). The deprecated digiminster URLs (retired 31 March 2026) are not used. Rejected: synthetic-only votes — live verification would be hollow.
- Decision: 2026-12-28 — No `ux-epic` or `arch-epic` companion commissioned (personal/internal stakes, consistent with Epics 1–2); the builder follows the source Given/When/Then for layout, colours, and states.
- Parked: voting-comparison and rankings CSV exports (source Stories 3.3–3.4) — the epic Boundaries exclude voting export ("Epic 2's export tools apply"); if wanted later, extend Epic 2's export module rather than rebuilding it here.
- Parked: absence reasons per vote (source Story 3.1) — the Commons Votes API does not publish per-vote absence reasons; revisit only if the data shows otherwise at build time.
- Open question: No success measures — `epics.md` defines no OKRs, so `Done when` checks have nothing to bind to; measured targets, if wanted, need John (`bmad-agent-pm`) in a fresh chat. Owner: Sofia.