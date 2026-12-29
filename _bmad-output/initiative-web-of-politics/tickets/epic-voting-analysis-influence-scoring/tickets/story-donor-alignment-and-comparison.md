---
tracker_id: ""
id: 2
type: story
title: "Citizens compare votes and see donor alignment"
parent: "epic-voting-analysis-influence-scoring"
covers: ["FR-10", "FR-21", "FR-9", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/VotingAnalysisController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/DonorAlignment.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/VotingComparison.java", "frontend/src/pages/PoliticianDetailPage.tsx", "frontend/src/services/api.ts"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: medium
---

# Citizens compare votes and see donor alignment

## Description

A citizen sees how consistently an MP votes alongside the party positions of
their top donors (alignment percentage, 80% threshold highlighted, donor
breakdown), and can put up to five MPs side by side on the same issues with
divergent votes highlighted and bloc/outlier flags. Both views sit on the
voting data seeded by story 3.1.

## Requirements

- **FR-10 — Alignment percentage:** WHEN a citizen views a politician's voting record with voting data, the platform shall show an overall donor alignment percentage, the number of divisions analysed and excluded (with the reason), and the period covered.
- **FR-10 — Donor position:** WHEN computing alignment, the platform shall treat a donor's position on a division as the strict-majority outcome (more Ayes than Noes among those who voted) of that donor's attributed party's *other* seeded MPs — excluding the politician in question — in that division. A division yields no recorded position for that party when no other seeded MP of the party voted or when their votes tie. Donors whose party attribution cannot be resolved are excluded from the percentage and listed as "no recorded position".
- **FR-10 — 80% threshold:** WHEN alignment on a topic is 80% or above, the platform shall highlight that section with a "High Donor Alignment (80%+)" banner and an explanation that the politician consistently votes in line with the majority positions of their donors' attributed parties — a proxy, because public data records no donor positions on divisions.
- **FR-10 — Breakdown:** WHEN a citizen opens the alignment breakdown, the platform shall list donors sorted by alignment percentage (descending) with shared-vote counts and the analysed date range; donors with no recorded position are listed with that label after those with positions, and the summary states how many of the analysed donors have no recorded position.
- **FR-10 — Threshold filter:** WHEN a citizen selects a donation threshold (All Donors / Significant £5,000+ / Major £20,000+), the platform shall recompute alignment using only donors at or above that threshold.
- **FR-21 — Comparison matrix:** WHEN a citizen selects 2–5 politicians and compares, the platform shall show vote outcomes per issue side by side (✓ Yes / ✗ No / ⊘ Absent) with divergent votes highlighted.
- **FR-21 — Bloc and outlier flags:** WHEN two politicians share 70% or more identical votes on the analysed issues, the platform shall flag them as a "Voting Bloc"; WHEN a politician votes differently from peers on the majority of issues, the platform shall flag them as a potential outlier with the differing percentage.
- **Failure — Comparison selection:** IF fewer than 2 politicians are selected, THEN the platform shall prompt for more selections and not render the matrix.
- **Failure — No voting data:** IF voting data is unavailable, THEN the alignment section shall state that alignment cannot be calculated.
- **UX-DR4 — Mobile:** WHEN the viewport is below 768px, the platform shall render the comparison as a vertical accordion and alignment metrics as large tappable cards.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the voting-record table and seed from story 3.1; exports remain out of scope (epic Boundaries).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-10 percentage | seeded MP with votes + attributed donations | overall % + analysed/excluded division counts + period shown | Live app UI check |
| FR-10 coverage exclusion | MP whose party's other seeded MPs did not vote (or tied) in a division (e.g. SNP: only Stephen Flynn seeded) | those divisions excluded from that party's position; counts reflect the exclusion; no implied completeness | Live app UI check |
| FR-10 threshold | alignment ≥ 80% on a topic | banner + proxy explanation | Live app UI check |
| FR-10 breakdown | open breakdown | donors sorted desc with shared-vote counts; "no recorded position" donors labelled, listed last, count stated | Live app UI check (route-intercepted fixture if the live seed has none) |
| FR-10 filter | select £20,000+ | alignment recomputed on major donors only | Live app UI check |
| FR-21 matrix | select 3 MPs | side-by-side ✓/✗/⊘ with divergence highlight | Live app UI check |
| FR-21 flags | two MPs ≥70% identical | "Voting Bloc" badge; outlier % when applicable | Live app UI check |
| Failure | 1 MP selected | prompt, no matrix | Live app UI check |
| UX-DR4 | viewport < 768px | accordion + cards | Live app UI check at mobile viewport |

Verify: on the live app, open a seeded MP's alignment section (percentage with analysed/excluded counts, threshold banner with proxy wording if ≥80%, breakdown sorted), change the threshold filter, then compare three MPs side by side and confirm divergence highlighting and bloc flags; at 375px confirm the accordion layout. Confirm the SNP-seeded MP shows excluded divisions (no other SNP MP voted) rather than a padded percentage, and prove the "no recorded position" listing at the UI seam with a route-intercepted fixture if the live seed has none.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/epic-voting-analysis-influence-scoring.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 3.2–3.3 Given/When/Then

## Notes

- Ruling — donor-position proxy **confirmed with amendments** (John, `bmad-agent-pm`, 2026-12-29): the source ACs assume recorded donor positions that public data does not contain, so the proxy stands — a donor's position on a division is the majority outcome of that donor's attributed party's seeded MPs in that division — with three amendments now written into the FR-10 clauses above:
  1. **Self-reference fix:** the majority is computed from the party's *other* seeded MPs, excluding the politician in question; a tie or a non-vote yields no recorded position for that division. Without this, an MP whose party has a single seeded MP (e.g. SNP: only Stephen Flynn) would score a misleading 100% against their own party's donors.
  2. **Honest coverage:** analysed/excluded division counts with reasons are shown; the percentage is never presented as complete coverage (the 7-MP seed makes party coverage per division genuinely thin).
  3. **Label honesty:** the 80% banner explanation names the proxy rather than asserting donor positions.
- Ruling — "no recorded position" donors: excluded from the percentage, listed in the breakdown with that label after donors with positions, and counted in the summary. Their absence is itself information (public data records no donor positions), so they are surfaced, not hidden.
- Ruling — rejected alternative: ship comparison-only (FR-21) and cut alignment. Alignment is the core of Epic 3's influence story and the proxy is defensible when labelled; the cost of being wrong is a labelling change, not a rebuild.
- Note: if a future call changes the proxy, only the alignment function changes — the comparison half (FR-21) is unblocked either way.
