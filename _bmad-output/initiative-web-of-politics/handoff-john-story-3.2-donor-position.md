# Handoff to John (bmad-agent-pm) — Story 3.2 donor-position decision

**Context:** Epic 3 "Voting Analysis & Influence Scoring". Story 3.2 — "Citizens compare votes
and see donor alignment" (FR-10, FR-21, FR-9, UX-DR4) — is refined and ready to build **except
for one open question** that needs your ruling. Ticket:
`_bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/tickets/story-donor-alignment-and-comparison.md`

## The problem

The source acceptance criteria (epics.md, Story 3.2) assume **donors hold a recorded position on
each vote**. Public data does not record that: we have donation records (who gave how much, to
which party/candidate) and MP division votes (how each MP voted), but no data linking a donor to
a stance on a specific division.

## The proposed proxy (recorded as an Assumption in the ticket)

A donor's position on a division = **the majority outcome of that donor's attributed party's
seeded MPs in that division**.

- Unattributed donors are excluded from the alignment percentage and listed as "no recorded
  position".
- The seed holds only 7 MPs across a few parties, so party-majority outcomes per division are
  thin; divisions with no seeded-MP vote for a party are excluded from that party's position, and
  coverage is recorded honestly rather than padded.

**If this call changes, only the alignment function changes** — the comparison half of Story 3.2
(FR-21, side-by-side vote comparison) does not depend on it and is unblocked either way.

## What we need from you

1. **Confirm, amend, or reject the proxy** — specifically:
   - Is "attributed party's seeded-MP majority outcome" an honest and defensible representation of
     a donor's position, or is it misleading enough to cut (e.g. ship comparison-only and drop the
     alignment metric)?
   - How should "no recorded position" donors be surfaced to citizens?
2. If you rule, **update the ticket's Assumption and the FR-10 acceptance criteria** to match, so
   the dev agent can build against settled ACs.
3. Note: the comparison half (FR-21) can proceed regardless; the blocker is only the alignment
   metric.

## Constraints to respect

- Voting data seeded from the Commons Votes API (Open Parliament Licence), 100 most-recent
  divisions per MP, seven source topics + "Other".
- The 7-MP seed means party coverage per division is genuinely thin — any AC should mandate honest
  coverage reporting, not implied completeness.
- Previous decision: no ux-epic/arch-epic companions for Epic 3 (personal-stakes project);
  builder follows epics.md Given/When/Then.

---

## Ruling (John, `bmad-agent-pm`, 2026-12-29) — CONFIRMED WITH AMENDMENTS

The ticket's Assumption and FR-10 acceptance criteria are updated; build against
`tickets/epic-voting-analysis-influence-scoring/tickets/story-donor-alignment-and-comparison.md`.

1. **Proxy confirmed** — a donor's position on a division is the majority outcome of
   that donor's attributed party's seeded MPs in that division. Rejected the
   comparison-only alternative: alignment is the core of Epic 3's influence story,
   and a labelled proxy is defensible; the cost of being wrong is a labelling change.
2. **Amendment — self-reference fix (correctness, not polish):** the majority is
   computed from the party's *other* seeded MPs, excluding the politician in question;
   a tie or a non-vote yields no recorded position for that division. Without this,
   an MP whose party has a single seeded MP (SNP: only Stephen Flynn) would score a
   misleading 100% against their own party's donors.
3. **Amendment — honest coverage:** the percentage shows analysed/excluded division
   counts with reasons; never implied completeness.
4. **Amendment — label honesty:** the 80% banner explanation names the proxy
   ("majority positions of donors' attributed parties") instead of asserting donor
   positions.
5. **"No recorded position" donors:** excluded from the percentage, listed in the
   breakdown with that label after donors with positions, count stated in the summary.
   Surfaced, not hidden — their absence is itself information.

FR-21 (comparison) is unaffected and was already unblocked.
