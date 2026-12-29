---
tracker_id: ""
id: 3
type: story
title: "Historical records validate before they merge or export"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-8"]
okrs: []
invariants: []
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/DataValidationResult.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ProcessedData.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/ValidationLogRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/DonationRepository.java"]
after: [2]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Historical records validate before they merge or export

## Description

Researchers trust exported data because nothing reaches them unvalidated. Imported
historical records pass schema-completeness, duplicate-detection, and
type-consistency checks before merging: valid records merge into production with
deduplication, invalid records are excluded and listed, and a quality report —
records processed, validation score, warnings — gates the export.

## Requirements

- **NFR-8 — Validation:** WHEN historical records are imported, the platform shall validate schema completeness, duplicates, and data-type consistency before merging them into production.
- **NFR-8 — Stage and merge:** WHEN staged records pass validation, the platform shall merge them into production with deduplication.
- **NFR-8 — Quality report:** WHEN validation runs, the platform shall produce a quality report showing records processed, a validation score, and warnings, and the export of a dataset shall carry that report's metadata.
- **Failure — Invalid records:** IF records fail validation, THEN the platform shall exclude them from the merge and list them in the report with reasons rather than merging them.
- **Failure — Unvalidated export:** IF an export is requested for a dataset that has not passed validation, THEN the platform shall refuse the export.

## Invariants & Boundaries

- Binding invariants: none beyond the epic's
- Must not change: the batch load mechanics (story 2) — this story is the gate after it.
- Depends on: story 2 (records to validate).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NFR-8 validation | import a fixture with malformed + duplicate records | only valid records merge | Automated test at the validation seam |
| NFR-8 stage and merge | valid staged records | merged with deduplication | Automated test |
| NFR-8 quality report | validation run | report with processed count, score, warnings; export metadata carries it | Automated test |
| Failure — invalid | invalid records present | excluded, listed with reasons | Automated test + negative test |
| Failure — unvalidated | request export of unvalidated dataset | export refused | Automated test + negative test |

Verify: on the seeded stack, import a fixture containing invalid and duplicate
records: only valid records merge; the quality report lists the excluded records
with reasons; requesting an export of an unvalidated dataset is refused.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 6.5 Given/When/Then

## Notes

- Risk rationale: medium — data integrity for researchers; a missed invalid record is a published error, so the exclusion list must be honest.
