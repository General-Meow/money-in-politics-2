---
tracker_id: ""
type: epic
title: "Community Engagement System"
parent: "initiative-web-of-politics"
covers: ["FR-15", "FR-16", "UX-DR5", "UX-DR6"]
okrs: []
invariants: ["INV-1", "INV-2"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: ["epic-citizen-explorer-foundation"]
refined: false
risk: medium
---

# Community Engagement System

## Description

Citizens can submit missing connections through a validated form, and moderators review them in a queue — with automated and manual checks against trusted UK sources — so the network map fills in honestly.

## Outcome

A citizen who knows an uncaptured connection can submit it with evidence, and a moderator can validate it against trusted sources before it enters the map.

## OKRs

None defined at this altitude; see the initiative's Notes.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.
- **INV-2 — Source etiquette:** IF the platform accesses a government data source, THEN it shall respect robots.txt and use official APIs first when available.

## Done when

- A submission with required fields and evidence is received with a tracking ID (FR-15, UX-DR5).
- The moderation queue lists pending submissions with flagged-item context and records validate/reject decisions (FR-16, UX-DR6).
- Validation checks run against trusted sources and log what was checked, by whom, and when.

## Boundaries

- Non-goal: the public validation feed itself — Story 6.6 in Epic 6 renders it (ownership flagged in the initiative's Notes).
- Non-goal: automated government ingestion pipelines — Epic 6.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 5

## Notes