---
tracker_id: ""
id: 7
type: story
title: "GDPR posture and a security scan gate the platform"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-3"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/config/SecurityConfig.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/SecurityScanReport.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/CommunityController.java", "frontend/src/App.tsx", "frontend/index.html"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# GDPR posture and a security scan gate the platform

## Description

The platform handles personal information about real people, even when public. This
story makes the posture explicit and enforced: only publicly disclosed information
displays, with a visible disclaimer; submissions require agreement to submit only
public information, with provenance recorded; first-time visitors get a cookie
consent banner with an essential-only option; and an OWASP ZAP scan gates the
pipeline — critical or high findings block deployment until resolved.

## Requirements

- **NFR-3 — Public information only:** WHEN the platform displays personal information about politicians or donors, it shall display only publicly disclosed information, show no private contact details, and show a disclaimer that only publicly disclosed information is displayed.
- **NFR-3 — Submission terms:** WHEN a user submits data, the platform shall require agreement to submit only publicly available information and shall record data provenance (source URLs) with the submission.
- **NFR-3 — Cookie consent:** WHEN a first-time visitor loads the site, the platform shall show a cookie consent banner explaining collected data with an essential-cookies-only option and a link to the privacy policy.
- **NFR-3 — Scan gate:** WHEN the OWASP ZAP security scan completes, the platform shall categorize findings by severity and block the deployment gate on any critical or high finding until resolved.
- **INV-1 — Public information only:** every surface shall display only publicly disclosed information and shall not display private contact details.
- **Failure — Unscanned build:** IF the security scan has not run or failed, THEN the deployment gate shall not pass as "clean".

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the submission flow's behavior beyond adding the terms agreement (Epic 5 stories own the flow).
- This story does not own ingestion scraping etiquette — that is story 4 (NFR-7 / INV-2).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NFR-3 public only | browse seeded politician/donor data | no private contact details anywhere; disclaimer visible | Live app UI check |
| NFR-3 terms | open the submission form | terms agreement required; provenance recorded on submit | Automated test + live check |
| NFR-3 consent | first visit with cleared storage | consent banner with essential-only option | Live app UI check |
| NFR-3 scan gate | run scan with a seeded critical finding | deployment gate blocked; report lists finding | Automated test at the gate seam |
| Failure — unscanned | gate queried with no scan result | gate does not pass | Automated test + negative test |

Verify: on the live app, no private contact details render on any seeded surface and
the disclaimer shows; the submission form requires the terms agreement; with cleared
storage a first visit shows the consent banner; a scan seeded with a critical finding
blocks the gate.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 6.3 and 6.11 Given/When/Then

## Notes

- Risk rationale: medium — GDPR exposure is a real-world compliance risk, but the platform's data is public record; enforcement and honesty of the gate are the stakes.
- Assumption: the ZAP scan runs against the locally deployed stack in the pipeline (baseline scan plus diff), not against production; the builder records the scan target at build time.
