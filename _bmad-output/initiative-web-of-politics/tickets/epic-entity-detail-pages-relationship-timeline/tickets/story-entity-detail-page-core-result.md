---
title: "Journalists reach any entity's detail page from the graph"
ticket: 1
status: built
interactive: true
review: "medium"
baseline_revision: "9cdcfdfd2e57890956846851bfb6ff9553a472e5"
---

# Story 4.1 result — entity detail page core

## What was built

Backend: `EntityServiceImpl` (new) resolves a connected entity (Donor or
PoliticalParty node) by its unique id from Neo4j and returns the FR-11
profile surface: name, type badge, donor status, connections summary
(donation recipients for donors, affiliated politicians for parties), source
attribution, and external links. Unknown ids → 404, blank ids → 400.
`EntityDetailsController` wires the profile endpoint to the service, drops the
conflicting per-controller `@CrossOrigin`, and maps `ResponseStatusException`
to real HTTP statuses (see Ruling 2). `EntityProfile` DTO reshaped to the
profile surface; new `ExternalLink` DTO. The story 4.2/4.3 endpoints remain
stubs.

Frontend: `EntityDetailPage` rebuilt — type badge, key details, connections
summary with links, source attribution footer, conditional external-links
section, breadcrumbs (Home → Politician → Entity via router state), dedicated
not-found state, mobile adaptation below 768px (`entity.css`). Reachability:
graph node labels are links to the entity page (desktop) and mobile node
buttons navigate on tap (long-press still shows the tooltip); the politician
page's top-donor links carry breadcrumb state. `api.ts` gains
`getEntityProfile` (404 → null → not-found state).

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-11 reachable | frontend/src/components/ConnectionGraph.tsx (node label `<a>` + mobile tap), frontend/src/pages/PoliticianDetailPage.tsx (donor link state) | `npx tsc --noEmit` + `npm run build`; served bundle contains link code; live route `http://localhost:3000/entity/company/donor-ec-104887` | Build clean; route 200; click-through NOT VERIFIED (no browser automation available) |
| FR-11 profile | backend-java/.../service/impl/EntityServiceImpl.java (getEntityProfile) | `EntityServiceImplTest.profileReturnsDonorWithConnectionsAndAttribution`; live `curl :8080/api/entities/profile/company/donor-ec-104887` | Test passes; live JSON: SABK LTD, COMPANY, donorStatus "Company", connection Wes Streeting (donation) |
| FR-11 attribution | EntityServiceImpl.sourceOf/fetchedAtOf (EC-register fallback + donation provenance) | `EntityServiceImplTest.profileFallsBackToDonationProvenanceWhenDonorNodeLacksSource`; live curl | Test passes; live `source` = "Electoral Commission donations register", `sourceFetchedAt` populated |
| FR-11 external links | EntityServiceImpl (empty list), frontend/src/pages/EntityDetailPage.tsx (conditional section), dto/ExternalLink.java | `EntityDetailsControllerTest.profileReturnsEntityShape` (array shape); seed has no external resources | Plumbing tested; live check DEFERRED — no seeded entity has a website (see Review S1) |
| FR-11 breadcrumbs | frontend/src/pages/EntityDetailPage.tsx (nav from router state), ConnectionGraph.tsx + PoliticianDetailPage.tsx (state passing) | tsc/build; bundle grep | Compiles and ships; live UI NOT VERIFIED (no browser automation) |
| INV-1 public info only | EntityProfile/ExternalLink/EntityConnection DTOs; seed writes | Review pass 2 (all rendered fields are public seed data; no contact fields exist) | Clean |
| Failure — unknown entity | EntityServiceImpl (404), EntityDetailsController @ExceptionHandler, api.ts (404 → null), EntityDetailPage (not-found state) | `EntityServiceImplTest.unknownIdThrowsNotFound`; `EntityDetailsControllerTest.unknownEntityReturnsNotFound`; live `curl` unknown id | Tests pass; live HTTP 404 observed |
| UX-DR4 mobile | frontend/src/pages/entity.css (@media max-width 768px, 44px tap targets) | tsc/build | Ships; live 375px check NOT VERIFIED (no browser automation) |
| Party profile (bonus surface) | EntityServiceImpl connectionsOf (party_affiliation) | `EntityServiceImplTest.profileReturnsPartyWithAffiliatedPoliticians`; live curl party-labour-party | Test passes; live: Labour Party, 6 connections, parliament source |
| Full backend suite | — | `mvn -f backend-java/graph-core/pom.xml test` (log /tmp/full-test3.log) | 93/93 pass, BUILD SUCCESS |
| Checkstyle | all touched Java files | `mvn checkstyle:check` + result XML inspection | 0 violations in EntityServiceImpl, EntityDetailsController, EntityProfile, ExternalLink |

## Review

- Level: medium (independent two-pass, fresh reviewer). Reviewer target: no
  subagent tool in this session; fell back to a fresh headless `pi -p`
  session (read-only tools, low thinking) per the orchestration fallback rule.
- Verdict: 2 low findings, no blockers.
  - **C1 (fixed):** stale `longPressFired` flag could swallow one mobile tap
    after a long-press ended outside the button. Fixed by resetting the flag
    at `handleLongPressStart`; frontend rebuilt and redeployed
    (bundle `index-ddknFrTl.js`).
  - **S1 (deferred, product/data decision):** FR-11 external-links live check
    is unreachable — no seed source provides websites/external resources, so
    the requirement's condition never fires. Plumbing (DTO, service list,
    conditional section) is implemented and shape-tested. Needs a seed data
    source or an explicit deferral; ticket file immutable, so recorded here.
- Coverage gaps: live UI click-throughs (reachability, breadcrumbs, mobile)
  not automatable in this environment — recorded NOT VERIFIED above; API and
  bundle-level evidence supplied instead.

## Rulings

- Ruling: `entityType` path segment is informational; lookup keys on the
  globally unique, namespaced node id - the frontend lowercases types in URLs
  and ids are unique across labels - cost if wrong: a mismatched type segment
  still returns the right entity because ids cannot collide.
- Ruling: added a controller-local `@ExceptionHandler` instead of fixing the
  platform-wide `/error` 403 masking in SecurityConfig - the seed/security
  files carry pre-existing checkstyle debt owned by the platform-quality
  cleanup ticket, and the story only requires its own failure case; cost if
  wrong: other endpoints (e.g. `/api/politicians/{unknown}`) still surface
  403 instead of 404 until the platform fix lands.
- Ruling: attribution falls back to the EC-register constant + donation
  provenance in the service instead of reformatting `SeedGraphRepository`
  (108 pre-existing violations) to add `source`/`fetchedAt` to donor nodes -
  all donor data originates from the EC register, so the fallback is honest;
  cost if wrong: a future non-EC donor source would need node-level
  provenance in the seed.

## Follow-ups noted (not actioned)

- Platform bug: every backend error (400/404) surfaces as 403 with an empty
  body because the ERROR dispatch to `/error` is blocked by
  `SecurityConfig.anyRequest().authenticated()`; affects all endpoints, not
  just this story. One-line fix: permit `/error` in SecurityConfig (that file
  has 14 pre-existing checkstyle violations, cleanup-ticket owned).
- Seed gap: donor nodes created by `upsertDonation` lack `source`/`fetchedAt`
  (`SeedGraphRepository.upsertDonation`); workarounded in the service.