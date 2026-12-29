---
tracker_id: ""
id: 4
type: story
title: "Moderators run automated source checks against trusted UK sources"
parent: "epic-community-engagement-system"
covers: ["FR-16"]
okrs: []
invariants: ["INV-1", "INV-2"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/config/ScrapingConfig.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/ScrapingService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/EcDonationsClient.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/SourceStatus.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/ValidationLogRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/CommunityController.java", "frontend/src/services/api.ts"]
after: [3]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Moderators run automated source checks against trusted UK sources

## Description

Before deciding, a moderator can run a source check on a submission. The platform
cross-checks the claimed connection against trusted UK sources — Parliament.uk, the
Electoral Commission, Companies House — using official APIs first, and returns one
of three outcomes with links: confirmed, not confirmed by an official source, or no
source confirmation available. Every check is logged with the sources consulted,
the date, and who ran it.

## Requirements

- **FR-16 — Check:** WHEN a moderator runs a source check on a submission, the platform shall query the trusted UK sources (Parliament.uk, Electoral Commission, Companies House) for matching records and return confirmed / unconfirmed / no-match with links to the records consulted.
- **FR-16 — Log:** WHEN a source check runs, the platform shall log the sources consulted, the check date, and the moderator who ran it on the submission record.
- **INV-2 — Source etiquette:** WHEN the platform accesses a government data source, THEN it shall respect robots.txt and use official APIs first when available.
- **INV-1 — Public information only:** the check results shall display only publicly disclosed information and shall not display private contact details.
- **Failure — Source unavailable:** IF a source is unavailable or rate-limited during a check, THEN the platform shall report the check as incomplete for that source and shall not report a confirmation or a denial for it.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only), `INV-2` (source etiquette)
- Must not change: the validate/reject flow (story 3) — a check informs a decision, it never decides.
- Depends on: story 3 (checks run on submissions a moderator reviews).
- Out of scope: manual verification mode (source Story 5.4) — deferred, epic Decision 2026-12-29.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-16 check | run a check on a submission with a stubbed source confirming | confirmed outcome with source link | Automated test at the client seam + live check |
| FR-16 check no-match | stub a source returning nothing | no-match outcome | Automated test |
| FR-16 log | run a check | sources, date, moderator logged on the submission | Automated test |
| INV-2 | inspect requests made by the check | official APIs used first; robots.txt respected | Automated test / code review |
| Failure — down | stub a source returning an error | check reported incomplete for that source, no confirmation guessed | Automated test + negative test |

Verify: on the live app with a stubbed confirming source, running a source check on
a pending submission returns "confirmed" with a link and the log shows the source,
date, and moderator; with the source stubbed down, the check reports incomplete
rather than guessing.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-community-engagement-system/epic-community-engagement-system.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 5.3 Given/When/Then

## Notes

- Risk rationale: medium — external APIs with rate limits and schema drift; the failure path (report incomplete, never guess) is the contract that protects data integrity.
- Assumption: check queries run against the real public APIs where they exist (following the `EcDonationsClient` pattern: stub-server fixture tests, live seed verification); where an API cannot answer a connection query, the check reports no-match rather than scraping around it — full ingestion (FR-17) stays parked.
