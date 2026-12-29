---
tracker_id: ""
id: 3
type: story
title: "Moderators validate or reject submissions with recorded decisions"
parent: "epic-community-engagement-system"
covers: ["FR-16"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/CommunityController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/CommunityService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ReviewDecision.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ReviewResult.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/CommunitySubmissionRepository.java", "frontend/src/pages/CommunitySubmissionsPage.tsx", "frontend/src/services/api.ts"]
after: [2]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Moderators validate or reject submissions with recorded decisions

## Description

The write side of moderation: a moderator opens a submission's detail panel and
decides. Validating puts the connection into the graph with the submitter credited
and the evidence source attributed; rejecting requires a reason from the fixed list
plus optional comments. Every decision is recorded with who decided and when, and a
decided submission can never be decided twice.

## Requirements

- **FR-16 — Detail panel:** WHEN a moderator opens a submission from the queue, the platform shall show the complete submission data and its evidence links.
- **FR-16 — Validate:** WHEN a moderator validates a submission, the platform shall mark it validated with the validation date and moderator, and create the connection in the graph with the submitter credited and the source attribution shown.
- **FR-16 — Reject:** WHEN a moderator rejects a submission without selecting a reason, the platform shall refuse the rejection and require a reason from (Cannot Verify, Insufficient Evidence, Duplicate, Data Already Exists, Other) with optional comments.
- **FR-16 — Record:** WHEN a decision is saved, the platform shall record the decision, the moderator, and the timestamp on the submission.
- **INV-1 — Public information only:** a validated connection shall carry only publicly disclosed information and shall not display private contact details.
- **Failure — Double decision:** IF a submission already carries a decision, THEN the platform shall refuse a second decision.
- **Failure — Unresolvable entities:** IF a validated submission's entities cannot be resolved in the graph, THEN the platform shall refuse validation and report why.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the queue review surface (story 2) and the submission form (story 1).
- Depends on: story 2 (the queue the decisions are made from).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-16 detail panel | open a submission | full data + evidence links shown | Live app UI check |
| FR-16 validate | validate a submission | connection in graph with credit + attribution; status Validated with date/moderator | Automated test + live check |
| FR-16 reject no reason | reject without a reason | refused; reason required | Automated test + negative test |
| FR-16 reject with reason | reject with reason + comments | rejection recorded; no connection created | Automated test + live check |
| FR-16 record | any decision | decision, moderator, timestamp recorded | Automated test |
| Failure — double | decide an already-decided submission | second decision refused | Automated test + live check |
| INV-1 | validated connection | only public information displayed | Live app UI check |

Verify: on the live app, validate a seeded submission: the connection appears in
the graph with submitter credit and source attribution; reject another without a
reason: refused; reject one with "Duplicate": recorded, no connection created;
attempt to re-decide a validated submission: refused.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-community-engagement-system/epic-community-engagement-system.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 5.2 Given/When/Then (validate/reject criteria)

## Notes

- Risk rationale: medium — first path that writes community data into the graph; correctness of credit/attribution and the no-double-decision rule are the stakes.
- Assumption: moderator gate follows story 2's minimal gate (epic Decision 2026-12-29).
