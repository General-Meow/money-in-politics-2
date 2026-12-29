---
tracker_id: ""
id: 2
type: story
title: "Historical donations from 2005 load in batches"
parent: "epic-platform-quality-accessibility"
covers: ["FR-22"]
okrs: []
invariants: []
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedLoader.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/DonationRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/PoliticianRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/ProcessedData.java"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Historical donations from 2005 load in batches

## Description

The platform starts from comprehensive history: donation records from 2005 onwards
load in chunks, with progress showing batches completed and remaining, and every
batch success or failure recorded in a transaction log. Re-running a load never
duplicates what is already stored. This story claims FR-22, folded into Epic 6 from
the initiative's parked coverage gap (epic Decision 2026-12-29).

## Requirements

- **FR-22 — Batch load:** WHEN a historical dataset load runs over records from 2005 onwards, the platform shall load the records in chunks and report progress showing batches completed and batches remaining.
- **FR-22 — Batch log:** WHEN a batch succeeds or fails, the platform shall record the batch outcome in a transaction log.
- **Failure — Idempotent re-run:** IF a load is re-run over data already stored, THEN the platform shall not duplicate existing records.
- **Failure — Malformed input:** IF a dataset file cannot be parsed, THEN the load job shall report the error and shall not silently store partial records.

## Invariants & Boundaries

- Binding invariants: none beyond the epic's (this story writes storage, not display)
- Must not change: the existing seed loader's real-data seed (Epic 1) — historical loading extends it.
- Validation of loaded records is story 3's gate, not this story's.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-22 batch load | load a historical fixture in chunks | records stored; progress shows completed/remaining batches | Automated test at the loader seam |
| FR-22 batch log | run a load | transaction log records each batch outcome | Automated test |
| Failure — re-run | run the same load twice | no duplicate records | Automated test |
| Failure — malformed | load a broken file | job reports the error; no silent partial store | Automated test + negative test |

Verify: on the seeded stack, load a multi-batch historical fixture: progress reports
batches completed and remaining; the transaction log shows each batch; a second run
adds no duplicates.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 6.7 Given/When/Then

## Notes

- Risk rationale: medium — bulk write path; idempotency and honest failure reporting are the correctness stakes.
