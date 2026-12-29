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
  (108 pre-existing violations) to add `source`/`fetchedAt` to donor nodes —
  all donor data originates from the EC register, so the fallback is honest;
  cost if wrong: a future non-EC donor source would need node-level
  provenance in the seed. *(Superseded at user request: the reformat and
  node-level provenance landed in the seed-provenance follow-up commit; the
  service fallback remains as a defensive path.)*

## Follow-ups noted

- ~~Platform bug: every backend error (400/404) surfaces as 403~~ — **FIXED**
  in a follow-up commit (see below); see "Platform fix included".
- ~~Seed gap: donor nodes created by `upsertDonation` lack `source`/`fetchedAt`~~
  — **FIXED** in the seed-provenance follow-up commit: `SeedGraphRepository`
  was brought fully checkstyle-clean (108 pre-existing violations → 0) and
  `upsertDonation` now writes `d.source`/`d.fetchedAt` on the donor node.
  Proven red→green via
  `SeedLoaderIntegrationTest.seedLoadsRealFormatRecordsWithSourceAttributionAndFetchDate`
  (donor-without-source count assertion). The service-side attribution
  fallback in `EntityServiceImpl` stays as a defensive path.

## Platform fix included: error statuses no longer masked as 403

User approved including the fix during story closeout.

- **Change:** `SecurityConfig.securityFilterChain` now permits `/error`
  alongside `/api/**`. Spring MVC forwards every error response through the
  ERROR dispatch to `/error`; with that path behind
  `anyRequest().authenticated()` the security filter chain replaced the
  original status with a 403 and an empty body. `SecurityConfig` was also
  brought fully checkstyle-clean (it carried 14 pre-existing violations and
  this edit touches it).
- **Live proof (real symptom seam):** before the fix,
  `curl :8080/api/politicians/mp-nope` → 403 (old container); after rebuild,
  → **404**. Same for `/api/entities/profile/company/<unknown>` (403 → 404),
  including through the nginx proxy on :3000. Known endpoints unchanged:
  `/api/politicians/mp-4504` → 200, `/api/entities/profile/...` → 200,
  `/health` → 200.
- **Test note:** no automated regression test added — MockMvc never performs
  the container-level ERROR dispatch (`ResponseStatusExceptionResolver`
  short-circuits), so any such test would pass vacuously with or without the
  fix; a draft `@WebMvcTest` was removed for that reason. The live
  before/after above is the proof. Full backend suite re-run after the
  change: see commit message.
- **Commit:** second commit on `master` after `e039c64` (see git log for the
  exact SHA).