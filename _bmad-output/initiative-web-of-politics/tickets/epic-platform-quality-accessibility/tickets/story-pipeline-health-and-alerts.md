---
tracker_id: ""
id: 5
type: story
title: "Pipeline health is visible and ingestion failures alert"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-6"]
okrs: []
invariants: []
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/HealthController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/PipelineHealthStatus.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/ScrapingPipelineRepository.java", "backend-java/graph-core/src/main/resources/application-prod.properties"]
after: [4]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Pipeline health is visible and ingestion failures alert

## Description

Operators need to know when the data stops. Per-source ingestion health — success
and failure counts, last successful run — is exposed on the health surface; sustained
failure past a configured threshold raises an alert carrying the source, error type,
and failure window. Where no alert channel is configured, failures still stay logged
and visible, so alerting is an enhancement, never the only safety net.

## Requirements

- **NFR-6 — Health metrics:** WHEN ingestion runs, the platform shall record per-source success and failure counts and the last successful run time, exposed on the health surface.
- **NFR-6 — Alerts:** WHEN a source's failure rate exceeds the configured threshold or a source fails repeatedly, the platform shall raise an alert carrying the source name, error type, and failure window.
- **Failure — No channel configured:** IF no alert channel is configured, THEN failures shall remain logged and visible on the health surface rather than disappearing.

## Invariants & Boundaries

- Binding invariants: none beyond the epic's
- Must not change: the fallback mechanics (story 4) — this story observes and alerts on them.
- Depends on: story 4 (failures worth alerting on).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NFR-6 metrics | run ingestion against stub sources | health surface shows per-source counts + last-success | Automated test + live check |
| NFR-6 alerts | stub a source failing past threshold | alert raised with source, error type, window | Automated test |
| Failure — no channel | alerts with no channel configured | failures logged and visible; no crash | Automated test + negative test |

Verify: on the seeded stack, the health surface shows per-source success/failure
counts and last-successful-run times; with a stubbed source failing past threshold,
an alert record is raised carrying source, error type, and window.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 6.10 and 6.12 (monitoring and alerting criteria)

## Notes

- Risk rationale: medium — operational honesty; a silent pipeline is worse than a broken one, so "logged even without alerting" is the contract.
- Assumption: alert delivery uses the simplest configured channel (log-level alert record plus optional webhook from config); no external paging service is wired — the map's Slack/PagerDuty specifics are treated as deployment choices, not story scope.
