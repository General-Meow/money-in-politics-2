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
refined: false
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

## Done when

- Voting records render filterable by issue/topic, and up to 5 politicians compare side by side (FR-9, FR-21).
- Donor alignment percentages display with the 80% high-alignment highlight (FR-10).
- Influence scores (donor concentration + connection diversity) rank politicians and appear on detail pages (FR-13).

## Boundaries

- Non-goal: voting data source integration beyond what the seed and Epic 6's pipelines provide.
- Non-goal: export of voting comparisons — Epic 2's export tools apply.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 3

## Notes