---
tracker_id: ""
id: 3
type: story
title: "Researchers rank politicians by influence scores"
parent: "epic-voting-analysis-influence-scoring"
covers: ["FR-13", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/VotingAnalysisController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/PoliticianInfluenceScore.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/DonationRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/PoliticianRepository.java", "frontend/src/pages/PoliticianDetailPage.tsx", "frontend/src/services/api.ts"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: medium
---

# Researchers rank politicians by influence scores

## Description

A researcher ranks politicians by a combined influence score built from donor
concentration (share of funding from a small pool) and connection diversity
(distinct relationship types and entity categories), sees the leaderboard with
expandable breakdowns and a minimum-score filter, and sees the same score as a
widget on each politician's detail page.

## Requirements

- **FR-13 — Combined score:** WHEN a citizen views the influence rankings or a politician's detail page, the platform shall show a combined influence score (0–100) with donor-concentration and connection-diversity sub-scores (0–100 each).
- **FR-13 — Concentration:** WHEN computing donor concentration, the platform shall score 0–100 from the share of a politician's total donations held by their top donors (higher = more concentrated in fewer donors).
- **FR-13 — Diversity:** WHEN computing connection diversity, the platform shall score 0–100 from the number of distinct relationship types and entity categories connected to the politician (higher = more diverse).
- **FR-13 — Rankings:** WHEN a citizen opens the influence rankings, the platform shall show all politicians ranked by combined score, each entry expandable to a breakdown (top 5 donors with percentages, relationship-type counts).
- **FR-13 — Threshold filter:** WHEN a citizen applies a minimum influence filter (Show All / High 80+ / Medium 50–79 / Low <50), the platform shall update the ranking list accordingly.
- **FR-13 — Detail widget:** WHEN a citizen views a politician's detail page, the platform shall show the influence score as a widget with the combined score, both sub-score gauges, and a plain-language explanation; a "See Breakdown" link expands the component charts.
- **FR-13 — High-concentration alert:** WHEN donor concentration exceeds 80, the platform shall show an alert badge noting the politician receives most funding from a small donor pool.
- **Failure — Insufficient data:** IF a politician has no donations or connections, THEN the platform shall show the influence widget as insufficient-data rather than a misleading score.
- **UX-DR4 — Mobile:** WHEN the viewport is below 768px, the platform shall render the influence widget as a compact card near the top of the page with stacked sub-score gauges.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: donation totals and connection graph (Epic 1); voting views (stories 3.1–3.2). Rankings CSV export stays parked (epic Boundaries).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-13 score | seeded MP with donations + connections | combined + sub-scores 0–100 on detail page | Live app UI check |
| FR-13 rankings | open rankings | politicians ranked desc, expandable breakdowns | Live app UI check |
| FR-13 filter | apply High 80+ | list updates to scores ≥80 | Live app UI check |
| FR-13 alert | concentration > 80 | alert badge with explanation | Live app UI check |
| Failure | MP with no donations/connections | insufficient-data state | Automated test + live check |
| UX-DR4 | viewport < 768px | compact card, stacked gauges | Live app UI check at mobile viewport |

Verify: on the live app, open the influence rankings for the seeded MPs:
scores rank descending with expandable top-donor and relationship-type
breakdowns; the threshold filter updates the list; a seeded MP's detail page
shows the widget; at 375px it renders as a compact card.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/epic-voting-analysis-influence-scoring.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 3.4 Given/When/Then

## Notes

- Assumption: exact scoring formulas are the builder's within the source's bounds — concentration from top-5 donor share of total donations scaled 0–100; diversity from distinct relationship types + entity categories scaled 0–100; combined as the mean of the two sub-scores. The source fixes the components, ranges, and bands (80–100 high, 0–30 low), not the arithmetic.
