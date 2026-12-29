---
title: "Citizens compare votes and see donor alignment"
ticket: 2
status: built
interactive: true
review: "medium (inline two-pass fallback; no reviewer subagent in this harness)"
baseline_revision: "54e4d1ea521417222331a64fc4ade36e0edc7676"
---

# Story 3.2 result — donor alignment + vote comparison (FR-10, FR-21, UX-DR4)

Built against John's amended ACs (ruling recorded in the ticket Notes, 2026-12-29): the
donor-position proxy stands with the three amendments — self-reference exclusion, honest
coverage counts, and label honesty. TDD per the new `story-tdd` rule: the pure computations
were specified by failing tests first (`VotingAlignmentComparisonTest`, red → green), then
wired to Neo4j.

## What was built

- **Alignment** (`VotingServiceImpl.getDonorAlignment` → pure `computeDonorAlignment`):
  - Donor's attributed party = the party the donor gave to; a donor who gave to more than one
    party has no resolvable attribution → "no recorded position" (ruling).
  - Party position per division = strict majority (more Ayes than Noes among those who voted)
    of the party's **other** seeded MPs — the analysed politician is excluded, so a party with
    a single seeded MP (SNP/Flynn) yields no positions at all; ties yield nothing.
  - Only AYE/NO votes are shareable; ABSENT is not a position.
  - Overall % = shared-vote-weighted match rate; per-topic % drives the 80%+ banners;
    analysed/excluded division counts with the exclusion reason; period covered.
  - Threshold filter `minDonationAmount` (0 / 5,000 / 20,000), donors at or above included.
  - Breakdown: positioned donors first (alignment desc), "no recorded position" donors last
    with the label, summary states the count.
- **Comparison** (`getVotingComparison` → pure `computeVotingComparison`): union of divisions
  across 2–5 selected MPs (topic-filterable), newest first, per-MP ✓/✗/⊘ outcomes with
  divergence highlighting; Voting Bloc pairs (≥70% identical); outlier flag (>50% of shared
  issues differing from peers, with the percentage). 400 on empty/>5 selection, 404 unknown.
- **UI**: `DonorAlignmentSection` on the detail page (metric card, coverage line, high-topic
  banners with proxy note, threshold select, breakdown); `ComparePoliticiansPage` at
  `/#/compare` (search + chip selection ≤5, topic filter, matrix / mobile accordion,
  bloc/outlier flags, fewer-than-two prompt). Entry point: search page links.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-10 percentage (overall % + analysed/excluded counts + period) | `VotingServiceImpl.computeDonorAlignment`; `DonorAlignmentSection` | `alignmentMatchesDonorPartyMajorityPositions`, `analysedAndExcludedDivisionCountsReflectCoverage`; Playwright `alignment: overall percentage shown`, `analysed/excluded counts + period` | Pass — live mp-4356: 100%, 96 analysed / 4 excluded, 2026-06-02 – 2026-12-14 |
| FR-10 donor position (strict majority of OTHER seeded MPs; ties/no-vote → none; unattributed excluded) | party-position Cypher (`WHERE other.id <> $politicianId`, `WHERE ayes <> noes`); attribution query | `tieOrNoOtherMpVotedYieldsNoRecordedPosition`, `unattributedDonorsAreListedAsNoRecordedPosition`; Playwright SNP block | Pass — live mp-4735 (only SNP MP): 100/100 divisions excluded, 32 SNP-attributed donors labelled, no overall % |
| FR-10 coverage exclusion (SNP case, no implied completeness) | same as above | Playwright `SNP: divisions excluded, not padded`, `exclusion reason shown`, `no misleading overall percentage` | Pass |
| FR-10 80% threshold (banner + proxy explanation) | `highTopics` banner in `DonorAlignmentSection` | Playwright `alignment: 80%+ banner with proxy wording` | Pass — live banner names the proxy |
| FR-10 breakdown (sorted desc, shared counts, no-position labelled last + count) | `computeDonorAlignment` ordering; breakdown list | `breakdownSortsPositionedDonorsDescendingThenNoPositionLast`; Playwright `breakdown rows + no-position labels`, `summary states no-position count` | Pass |
| FR-10 threshold filter (All / £5,000+ / £20,000+) | `minDonationAmount` param + select | `donationThresholdFilterExcludesSmallerDonors`; `AlignmentComparisonControllerTest.alignmentPassesTheDonationThresholdFilter`; Playwright `threshold filter recomputes` | Pass — live 39 → 17 donors at Major |
| FR-21 matrix (2–5 MPs, ✓/✗/⊘, divergence highlight) | `computeVotingComparison`; `ComparePoliticiansPage` | `matrixRowsCarryOutcomesAndFlagDivergence`, `rowsOnlyIncludeDivisionsWithAtLeastOneSelectedVote`; Playwright `matrix with 3 MP columns`, `divergent rows highlighted`, `outcome icons rendered` | Pass — live 3 MPs, 286 rows, 7 divergent |
| FR-21 flags (bloc ≥70%, outlier >50% with %) | pair/pairwise scans in `computeVotingComparison` | `blocFlagAtSeventyPercentIdentical`, `noBlocBelowSeventyPercent`, `outlierFlagWhenDifferingFromPeersOnMajorityOfIssues`; Playwright `Voting Bloc flag`, `outlier flag with percentage` | Pass — live: Rayner↔Starmer 100% bloc; Flynn outlier 63.6% |
| Failure — comparison selection (<2 MPs) | UI prompt; backend 400 on empty | `comparisonWithNoSelectionIs400`, `comparisonWithMoreThanFiveIs400`; Playwright `1 MP shows prompt, no matrix` | Pass |
| Failure — no voting data | `computable=false` branch | `noVotingDataIsNotComputable`; UI state text in `DonorAlignmentSection` | Automated test (every seeded MP has votes; live path unreachable with current seed) |
| UX-DR4 mobile (<768px) | `alignment.css` / `compare.css` media queries + accordion | Playwright `mobile: alignment metric card fits 375px`, `comparison renders as accordion` | Pass |
| INV-1 (public information only) | alignment/comparison derive only from seeded EC + Commons Votes data | code review of `VotingServiceImpl` | Pass — no new data sources |
| Must not change (3.1 voting record/seed; exports) | `getVotingRecord` untouched; new read-only methods | full `mvn test` 84/84 incl. 3.1 suite; voting section unchanged live | Pass |

Full suite: `cd backend-java/graph-core && DOCKER_HOST=unix:///var/run/docker.sock mvn test` → **84/84** (was 60; +24: 16 pure computation, 8 controller contract).
Frontend: `cd frontend && npm run build` → clean.
Checkstyle (team rule): plugin check on main sources + Checkstyle 9.3 CLI (google_checks.xml)
on test sources → **0 violations** in every touched file.
Live: Docker stack up, seed complete; Playwright `/tmp/pwcheck/alignment-compare-check.mjs`
→ **19/19** (/tmp wiped on reboot — rewrite from this table if gone).

## Review

- Level: **medium**, inline two-pass fallback (no reviewer subagent in this harness).
- Pass 1 (cold diff): traced both pure computations against their unit expectations, the
  Neo4j queries (attribution, party positions, votes union) through the DTOs to the UI, and
  the controller contract tests; verified the GJF reformat hunks changed no behaviour.
- Pass 2 (contract/spec): John's three amendments checked clause by clause (self-reference
  exclusion proven by the live SNP case; coverage counts shown with reasons; banner names the
  proxy); failure ACs at every entry point; must-not-change boundaries.
- Findings: **zero** in repository code. Two check-script-only fixes during live verification
  (stale search-result DOM race; counting the pre-refetch 2-MP matrix) — test harness issues,
  not product defects.
- Rejected: none.

## Rulings

- Ruling: donor attribution = the party the donor gave to; multi-party donors have no
  resolvable single attribution → "no recorded position". The seed carries no other donor→party
  signal; cost if wrong: a better attribution source changes one query.
- Ruling: overall alignment is shared-vote-weighted (sum matched / sum shared), not the mean of
  per-donor percentages — weighting reflects how much shared evidence each donor carries;
  cost if wrong: one line in `computeDonorAlignment`.
- Ruling: a division where the MP was ABSENT but a party position exists counts as *analysed*
  (a position was computed) but not *shared* (nothing to align); cost if wrong: coverage count
  shifts by the absent-vote divisions.
- Ruling: topics with zero shared votes are omitted from the topic list rather than shown as 0%
  — 0% would imply measured disagreement where there is no evidence; cost if wrong: add a
  zero-fill.
- Ruling: backend accepts a single-MP comparison (200) and the UI prompts instead — the AC's
  failure case is a selection-prompt seam, not a server error; cost if wrong: tighten to 400.
- Live note: `/api/voting/compare` with no params or 6 ids returns 403 live (Spring Security,
  same pre-existing pattern as unknown-politician 403); unit tests prove the 400/404 contract.
