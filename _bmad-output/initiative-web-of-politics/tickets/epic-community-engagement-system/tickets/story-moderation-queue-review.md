---
tracker_id: ""
id: 2
type: story
title: "Moderators see pending submissions with flagged context"
parent: "epic-community-engagement-system"
covers: ["FR-16", "UX-DR6"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/CommunityController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/CommunityService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/CommunitySubmissionRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ReviewResult.java", "frontend/src/pages/CommunitySubmissionsPage.tsx", "frontend/src/services/api.ts"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: low
size: small
---

# Moderators see pending submissions with flagged context

## Description

The read side of moderation: a moderator opens the queue and sees every pending
submission with the information needed to triage it — ID, timestamp, suggested
relationship type, source and target entities, evidence summary — plus a pending
counter, and community-flagged items show why they were flagged. Decisions land in
story 3; this story is review-only.

## Requirements

- **FR-16 — Queue:** WHEN a moderator opens the moderation queue, the platform shall list pending submissions with submission ID, timestamp, suggested relationship type, source and target entities, and an evidence summary.
- **UX-DR6 — Flagged context:** WHEN a listed submission carries community flags, the queue shall display the reason it was flagged as context.
- **FR-16 — Counter:** WHEN the number of pending submissions changes, the platform shall show the pending count.
- **Failure — Empty queue:** IF there are no pending submissions, THEN the platform shall show an empty state instead of a blank list.
- **INV-1 — Public information only:** the queue shall display only publicly disclosed information and shall not display private contact details.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the submission form and storage (story 1).
- Depends on: story 1 (submissions to review must exist).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-16 queue | submissions pending | list with ID, timestamp, type, entities, evidence summary | Live app UI check |
| UX-DR6 flags | a flagged submission exists | flag reason shown as context | Live app UI check |
| FR-16 counter | submit another connection | pending count updates | Live app UI check |
| Failure — empty | no pending submissions | empty state | Automated test + live check |
| INV-1 | submissions reference individuals | no private contact details rendered | Live app UI check |

Verify: on the live app with two submitted connections, the queue lists both with
their key fields and shows a pending count of 2; an empty queue shows the empty state.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-community-engagement-system/epic-community-engagement-system.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 5.2 Given/When/Then (review surface only)

## Notes

- Risk rationale: low — read-only view over stored submissions; no writes, no external calls.
- Assumption: moderator access is gated by a minimal moderator gate (no auth system exists in the app today) — recorded as an epic Decision 2026-12-29; the builder implements the smallest gate and records it, to be replaced if real auth lands.
