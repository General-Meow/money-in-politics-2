---
tracker_id: ""
id: 1
type: story
title: "Citizens submit a missing connection and get a tracking ID"
parent: "epic-community-engagement-system"
covers: ["FR-15", "UX-DR5"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/CommunityController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/CommunityService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/CommunitySubmissionRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ConnectionSubmission.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/SubmissionDTO.java", "frontend/src/pages/CommunitySubmissionsPage.tsx", "frontend/src/services/api.ts"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Citizens submit a missing connection and get a tracking ID

## Description

A citizen who knows of a connection the platform does not capture can submit it
through a portal: two searchable entity selectors, the relationship type, and
required supporting evidence. The form marks required fields and shows validation
messages; a valid submission is stored and answered with a tracking ID the citizen
can use to follow it.

## Requirements

- **FR-15 — Form:** WHEN a citizen opens the community submission page, the platform shall show a form with two searchable entity selectors, a relationship type chosen from the platform's relationship categories, and a supporting evidence/source field.
- **UX-DR5 — Required markers:** WHEN the submission form renders, the platform shall clearly mark required fields.
- **UX-DR5 — Validation:** WHEN a citizen submits with a missing required field, the platform shall show a validation message and shall not store the submission.
- **FR-15 — Tracking:** WHEN a submission passes validation, the platform shall store it and show a success confirmation with a tracking ID.
- **INV-1 — Public information only:** the submission form shall request only publicly available information and shall not request private contact details.
- **Failure — Unknown entity:** IF a selected entity cannot be resolved to a known entity, THEN the platform shall prompt the citizen to re-select rather than store an unresolvable submission.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the politician search and entity selectors' existing behavior (Epic 1).
- Depends on: Epic 1's entity search, which the form's selectors use.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-15 form | open the submission page | two entity selectors, relationship type, evidence field | Live app UI check |
| UX-DR5 markers | form renders | required fields marked | Live app UI check |
| UX-DR5 validation | submit with evidence missing | validation message; nothing stored | Automated test + live check |
| FR-15 tracking | submit a valid connection | success confirmation with tracking ID; submission stored | Automated test + live check |
| INV-1 | form fields | no request for private contact details | Live app UI check |
| Failure — unknown | select an entity that cannot be resolved | re-selection prompt | Live app UI check |

Verify: on the live app, submit a valid connection between two seeded entities with
evidence: a tracking ID is shown and the submission is stored; remove the evidence
and submit: a validation message appears and nothing is stored.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-community-engagement-system/epic-community-engagement-system.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 5.1 Given/When/Then

## Notes

- Risk rationale: medium — new write path into the data store; validation correctness is the main risk.
- Assumption: submissions are stored transactionally (PostgreSQL per the architecture decision) via the existing `CommunitySubmissionRepository` scaffolding; the builder extends it rather than adding a new store.
