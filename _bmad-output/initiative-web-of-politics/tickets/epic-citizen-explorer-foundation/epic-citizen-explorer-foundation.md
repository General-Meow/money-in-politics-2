---
tracker_id: ""
type: epic
title: "Citizen Explorer Foundation"
parent: "initiative-web-of-politics"
covers: ["FR-1", "FR-2", "FR-3", "UX-DR1", "UX-DR2", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: []
refined: false
risk: medium
---

# Citizen Explorer Foundation

## Description

Citizens can find any UK politician by name or constituency and see their donation overview and quick connection graph. Per Decision 2026-12-28, the epic opens with a thin seed of real politician and donor data folded into its opening story, so the real-data → graph → UI path is proven before anything else is built.

## Outcome

A concerned citizen can look up their MP, see who gave to them, and grasp the politician's immediate connections — on real UK data, from day one.

## OKRs

None defined at this altitude; see the initiative's Notes.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.

## Done when

- A citizen searches a real seeded politician by name or constituency and lands on a detail page (FR-1).
- The detail page shows real donation totals and a top donors list (FR-2).
- The quick connection graph renders real seeded connections with a type legend, on desktop and mobile (FR-3, UX-DR1, UX-DR4).
- Entity-type filtering works with minimal clicks (UX-DR2).

## Boundaries

- Non-goal: advanced exploration, timeline slider, and exports — Epic 2.
- Non-goal: voting analysis and influence scores — Epic 3.
- Non-goal: full historical ingestion and automation — Epic 6.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 1

## Notes

- Decision: 2026-12-28 — A thin "load a minimal seed of real politician + donor data" folds into this epic's opening story (inherited from the initiative; Paul's call).
- Open question: Seed data source — which real dataset (and its licence and freshness) the minimal seed loads from; owner: Paul with Sofia, before slicing.