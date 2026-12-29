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
refined: true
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

## Requirements

Adopted from the parent initiative — the parent lines are this epic's only input, kept verbatim (no elicitation). Full Given/When/Then criteria live in `planning-artifacts/epics.md` Stories 5.1–5.4.

- **FR-15 — Community submissions:** WHEN a citizen knows of a connection the platform does not capture, the platform shall accept a submission through a portal with required fields and supporting evidence.
- **FR-16 — Moderation queue:** WHEN a moderator reviews submissions, the platform shall provide a moderation queue to review and validate submissions, checking them against trusted UK sources.
- **UX-DR5 — Form validation:** WHEN the submission form renders or fails validation, the platform shall show clear validation messages and required-field indicators.
- **UX-DR6 — Flagged context:** WHEN the moderation queue shows flagged items, the platform shall display context about why they were flagged.
- **Failure — Missing evidence:** IF a submission lacks a required field, THEN the platform shall refuse it with a validation message and a tracking-free error rather than storing it.
- **Failure — Unverifiable:** IF a submission cannot be confirmed against trusted sources, THEN the platform shall not create a connection and shall require a recorded rejection reason.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1** | Community submission portal — form, validation, tracking ID, stored submission (source Story 5.1) | FR-15, UX-DR5 | INV-1 | — |
| **2** | Moderation queue review — pending list with flagged context and counters, read-only (source Story 5.2) | FR-16, UX-DR6 | INV-1 | — |
| **3** | Validate and reject decisions — connection enters the map with credit; rejection requires a reason; decisions recorded (source Story 5.2) | FR-16 | INV-1 | — |
| **4** | Automated source checks — cross-check against Parliament.uk / Electoral Commission / Companies House, logged (source Story 5.3) | FR-16 | INV-1, INV-2 | — |

## Done when

- A submission with required fields and evidence is received with a tracking ID (FR-15, UX-DR5).
- The moderation queue lists pending submissions with flagged-item context and records validate/reject decisions (FR-16, UX-DR6).
- Validation checks run against trusted sources and log what was checked, by whom, and when.

## Boundaries

- Non-goal: the public validation feed itself — FR-19 stays parked until this epic ships (see the initiative's Notes); there is no Epic 6 feed story.
- Non-goal: automated government ingestion pipelines — Epic 6.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 5

## Notes

- Decision: 2026-12-29 — Epic 5 slices into four stories (approved by user): 5.1 submission portal; 5.2 moderation queue review (read-only); 5.3 validate/reject decisions; 5.4 automated source checks. Source Story 5.4 (manual verification mode) is deferred — it only matters when sources are down, which is Epic 6's resilience ground, and the epic's `Done when` does not need it. Rejected: including manual verification now.
- Decision: 2026-12-29 — Sizing per the project story-size rules (`_bmad/custom/rules.toml`): no story may exceed medium; 5.2 is small, the rest medium.
- Decision: 2026-12-29 — No `ux-epic` or `arch-epic` companion commissioned (personal/internal stakes, consistent with Epics 1–3); the builder follows the source Given/When/Then.
- Decision: 2026-12-29 — Moderator identity: the app has no auth system today; queue and decisions are gated by a minimal moderator gate recorded as an Assumption in stories 5.2–5.4, to be replaced if real auth lands. Owner: Sofia.