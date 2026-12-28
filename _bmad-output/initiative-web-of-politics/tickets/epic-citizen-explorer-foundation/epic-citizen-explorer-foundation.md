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
status: done
refined: true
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

## Requirements

The parent initiative's lines are this epic's only input (Spec Operation: parent IDs stay verbatim, no elicitation). Empty-state, no-match, and single-type failure criteria live in `planning-artifacts/epics.md` Stories 1.1–1.4 and land in each story's verification, not as new ids.

- **FR-1 — Politician search:** The platform shall let a citizen search for any politician by name or constituency across all UK jurisdictions (Westminster, Scottish Parliament, Welsh Senedd, Northern Ireland Assembly, local councils).
- **FR-2 — Donation overview:** The platform shall display a donation overview for an MP or Member showing total amounts and a top donors list.
- **FR-3 — Quick connection graph:** The platform shall show a quick connection graph of a politician's immediate connections (family ties, top donors, current party affiliation).
- **UX-DR1 — Pan/zoom:** The graph visualization shall support smooth pan/zoom interactions for network exploration.
- **UX-DR2 — Minimal-click filtering:** Entity-type filtering shall work with minimal clicks (dropdown or filter panel).
- **UX-DR4 — Responsive layout:** The responsive layout shall adapt from desktop to mobile views with appropriate breakpoint transitions.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1** | Load the minimal real seed, then a citizen searches a seeded politician and sees real donation totals and top donors (source Stories 1.1–1.2) | FR-1, FR-2, UX-DR4 | INV-1, INV-2 | — |
| **2** | Quick connection graph with type legend plus entity-type filtering, on the detail page (source Stories 1.3–1.4) | FR-3, UX-DR1, UX-DR2, UX-DR4 | INV-1 | — |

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
- Decision: 2026-12-28 — Epic 1 slices into two chunky journey stories, not one entry per source story: entry 1 folds the seed load with source Stories 1.1–1.2 (search + donation overview), entry 2 folds source Stories 1.3–1.4 (quick graph + entity-type filter) and waits on entry 1. Rejected: the four-source-story cut — 1.2 is a section of the detail page 1.1 opens and 1.4 is a control over 1.3's graph, so neither verifies as a journey on its own.
- Decision: 2026-12-28 — Stakes read as personal/internal for this epic: no `ux-epic` or `arch-epic` companion commissioned; the source's Given/When/Then criteria plus the UX-DR lines are this epic's UX contract, cited by every UI-bearing entry.
- Decision: 2026-12-28 — Seed dataset settled: Electoral Commission donations register (official, OGL) plus parliament.uk member data (Open Parliament Licence) — Paul's call. Entry 1's `unknown` cleared; the donation mapping rule is settled in story 1's Notes (donor → party or politician; party donations surface via the party–politician relationship).