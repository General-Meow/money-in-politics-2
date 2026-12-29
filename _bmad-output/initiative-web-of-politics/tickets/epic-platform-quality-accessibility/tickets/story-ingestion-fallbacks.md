---
tracker_id: ""
id: 4
type: story
title: "Ingestion falls back gracefully when a government source fails"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-6", "NFR-7"]
okrs: []
invariants: ["INV-2"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/config/ScrapingConfig.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/ScrapingService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/ScrapingPipelineRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ScrapeResult.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/EcDonationsClient.java"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Ingestion falls back gracefully when a government source fails

## Description

Government APIs change and go down; the platform's data must not. When a source
rate-limits, ingestion serves cached data within its validity window with a visible
notice; when a source changes schema or errors, the platform tries alternate access
methods and logs which source failed and why; when nothing works, it serves partial
data flagged as degraded instead of failing silently or going stale without notice.

## Requirements

- **NFR-6 — Cache fallback:** WHEN a source rate-limits or fails and cached data is within its validity window, the platform shall serve the cached data with a "source temporarily unavailable" notice.
- **NFR-6 — Fallback chain:** WHEN a source returns errors or a schema mismatch, the platform shall try alternate access methods for that source and shall log which source failed and why.
- **NFR-6 — Partial data:** IF no fallback succeeds for a source, THEN the platform shall serve partial data flagged as degraded rather than failing the whole ingestion.
- **NFR-7 — Compliance:** WHEN the platform accesses data sources, it shall respect robots.txt and use official APIs first when available.
- **INV-2 — Source etiquette:** WHEN the platform accesses a government data source, THEN it shall respect robots.txt and use official APIs first when available.
- **Failure — Cache expired:** IF a source fails and cached data is outside its validity window, THEN the platform shall report the data as stale with its age rather than presenting it as current.

## Invariants & Boundaries

- Binding invariants: `INV-2` (source etiquette)
- Must not change: the seed loaders' existing client patterns (Epic 1, story 3.1) — fallback wraps them.
- Alerting on these failures is story 5.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NFR-6 cache fallback | stub source returning 429/error; cache within TTL | cached data served with notice | Automated test at the client seam |
| NFR-6 fallback chain | stub source returning schema mismatch | alternate method tried; failure logged with source + reason | Automated test |
| NFR-6 partial data | all methods fail | partial data served, flagged degraded | Automated test + negative test |
| NFR-7 / INV-2 | inspect requests | official APIs first; robots.txt respected | Automated test / code review |
| Failure — stale | source fails; cache outside TTL | data reported stale with age | Automated test |

Verify: on the seeded stack with stubbed sources, a rate-limited source serves
cached data with a notice; a schema mismatch triggers the fallback chain and a
failure log naming source and reason; with every method stubbed down, partial data
is served flagged degraded.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 6.4 Given/When/Then

## Notes

- Risk rationale: medium — external dependencies with rate limits and drift; the contract that matters is never presenting stale or partial data as current without a flag.
