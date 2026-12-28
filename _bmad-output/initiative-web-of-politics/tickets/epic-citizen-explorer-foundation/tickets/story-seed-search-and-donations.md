---
tracker_id: ""
id: 1
type: story
title: "Citizens find their MP and see who funds them, on real data"
parent: "epic-citizen-explorer-foundation"
covers: ["FR-1", "FR-2", "UX-DR4"]
okrs: []
invariants: ["INV-1", "INV-2"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/PoliticianController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/PoliticianService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/PoliticianRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/DonationRepository.java", "frontend/src/pages/PoliticianSearchPage.tsx", "frontend/src/pages/PoliticianDetailPage.tsx", "frontend/src/services/api.ts", "docker-compose.yml"]
after: []
assignee: ""
refined: true
hitl: false
risk: high
---

# Citizens find their MP and see who funds them, on real data

## Description

Main point: after this story a citizen can search a real UK politician, open their page, and see real registered donation totals and top donors — and the path that makes it possible (official UK data → graph → UI) exists and runs from day one.

- **Real seed (the opening decision):** a small set of real MPs from parliament.uk member data, and registered donations from the Electoral Commission register, load into the graph with source attribution and fetch date stored per record. Official sources only, per INV-2. Donations record as donor → recipient, where the recipient is a party or a specific politician: EC register donations are to parties and surface in affiliated MPs' overviews via the party–politician relationship.
- **Search:** a citizen searches by name or constituency across UK jurisdictions and gets a results list, or a clear empty state.
- **Detail page:** the searched politician's page shows a donation summary (total, unique donors, date range) and a top-donors list with entity-type badges.

The scaffolded `PoliticianController` / `PoliticianService` interfaces and the two React pages already sketch this surface; the story implements them — no service implementations exist yet.

## Requirements

- **FR-1 — Seed load:** WHEN the seed loader runs, the platform shall load real MP records from parliament.uk member data and registered donations from the Electoral Commission register, storing source attribution and fetch date per record.
- **FR-1 — Donation recipients:** the platform shall record each donation as donor → recipient, where the recipient is a political party or a specific politician.
- **FR-1 — Party attribution:** IF a donation's recipient is a party, THEN the platform shall include it in the donation overviews of that party's affiliated politicians via the party–politician relationship.
- **FR-1 — Direct donations:** the platform shall support donations whose recipient is a specific politician and display them in that politician's overview without a party link.
- **FR-1 — Search results:** WHEN a citizen submits a name or constituency, the platform shall return matching politicians with name, role, current party, and constituency/jurisdiction.
- **FR-1 — Result navigation:** WHEN a citizen clicks a search result, the platform shall open that politician's detail page without another search.
- **FR-1 — Disambiguation:** IF multiple politicians match the query, THEN the platform shall show each result's constituency and jurisdiction so the citizen can tell them apart.
- **FR-1 — No match:** IF no politician matches within search tolerance, THEN the platform shall show a "No politicians found" message with guidance text.
- **FR-2 — Donation summary:** WHEN a politician's detail page loads, the platform shall display total donations in formatted currency, the unique-donor count, and the donation date range.
- **FR-2 — Top donors:** WHEN a politician has received donations, the platform shall display top donors by amount with donor name, entity-type badge (Company, Individual, Political Party), amount, and donation date.
- **FR-2 — Full list reveal:** WHEN a citizen activates "View All Donations", the platform shall show or expand the full donation list.
- **FR-2 — Pagination:** WHEN a politician has more than 20 donations, the platform shall page or scroll the full list at 10–20 items per page.
- **UX-DR4 — Search on mobile:** WHEN viewed below the mobile breakpoint, the platform shall render results as a scrollable card list with the search box at the top and touch-friendly controls.
- **UX-DR4 — Summary on mobile:** WHEN viewed on mobile, the platform shall place the donation summary above the top-donors list with tappable donor cards.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only), `INV-2` (source etiquette — official APIs first, robots.txt respected)
- Must not change: endpoints and pages owned by later epics — advanced graph exploration (Epic 2), voting analysis (Epic 3), entity detail pages (Epic 4), community submissions (Epic 5).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-1 (seed) | Seed loader against an empty graph | Seeded MP and donation records present, each with source attribution and fetch date | Automated check querying the graph |
| FR-1 (party attribution) | Seeded donation to a party with an affiliated MP | The donation appears in that MP's overview via the party relationship | Automated check at the donations API |
| FR-1 (direct donation) | Seeded donation directly to a politician | It appears in that politician's overview without a party link | Automated check at the donations API |
| FR-1 (search hit) | Search a seeded MP by name or constituency | Matching summaries: name, role, party, constituency | Automated test at the search API |
| FR-1 (no match) | Search a string no politician matches | "No politicians found" with guidance text | Live app UI check |
| FR-2 (summary) | Open a seeded politician's detail page | Total, unique-donor count, and date range shown | Live app UI check |
| FR-2 (top donors) | Seeded politician with at least one donation | Top donors with name, entity badge, amount, date | Live app UI check |
| FR-2 (pagination) | Seeded politician with more than 20 donations | Full list paginates at 10–20 per page | Automated test at the donations API |
| UX-DR4 (mobile) | Search and detail pages below 768px width | Card-list results; summary above donor cards; touch-friendly controls | Live app UI check at mobile viewport |

Verify: with docker-compose up and the seed loaded, search a seeded MP's name in the UI, open the result, and confirm the donation summary and top-donors list show the seeded real figures; then search a nonsense string and confirm the empty state appears.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-citizen-explorer-foundation/epic-citizen-explorer-foundation.md, section Requirements
- ux criteria — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 1.1 and 1.2 Given/When/Then
- data model — brief-web-of-politics-2026-06-06.md, Appendix B: Data Dictionary (Donation entity)

## Notes

- Decision: 2026-12-28 — Seed sources are the Electoral Commission donations register (official, OGL) plus parliament.uk member data (Open Parliament Licence); Paul's call, recorded in the epic Notes.
- Decision: 2026-12-28 — Donation mapping settled by Paul: record donations as donor → recipient (party or politician); party donations surface in affiliated MPs' overviews via the existing party–politician affiliation relationship; keep the capacity for direct donor → politician donations. The brief's Appendix B Donation model (donor_id → recipient_id) already supports either recipient, so nothing upstream changes.
- Seam: source Story 1.2's "click a donor → their detail page" is delivered by Epic 4 (FR-11); this story renders donor entries and links only.
- Risk reason (high): the real-data → graph → UI path is the epic's premise; if the seed or the data model is wrong, every later epic builds on it.
- Beyond criteria (high-risk check): confirm the seed loader is re-runnable against a populated graph without duplicating records before first use.
- Decision: 2026-12-28 — No mockups or DESIGN.md for this epic (stakes recorded in the epic Notes); the builder follows the source Given/When/Then for layout and states.