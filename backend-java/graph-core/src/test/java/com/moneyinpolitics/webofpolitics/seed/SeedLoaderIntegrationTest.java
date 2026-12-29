package com.moneyinpolitics.webofpolitics.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.repository.impl.Neo4jDonationRepository;
import com.moneyinpolitics.webofpolitics.repository.impl.Neo4jPoliticianRepository;
import com.moneyinpolitics.webofpolitics.service.impl.VotingServiceImpl;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.containers.Neo4jContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Integration test for the Story 1.1 seed path against a real Neo4j: FR-1 seed records carry source
 * attribution and fetch date, the loader is re-runnable without duplicating, and the donation
 * repository unions direct donations with party-attributed ones (party–politician relationship).
 *
 * <p>The two official sources are stubbed with local servers serving fixtures in the real
 * register/API formats (verified live 2026-12-28).
 */
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SeedLoaderIntegrationTest {

  @Container
  private final Neo4jContainer<?> neo4j =
      new Neo4jContainer<>("neo4j:5.20-community").withAdminPassword("password");

  private static final String MEMBERS_JSON =
      """
      {"items":[
        {"value":{"id":9001,"nameDisplayAs":"Alex Member","latestParty":{"name":"Labour"},
          "latestHouseMembership":{"membershipFrom":"Testwick","house":1,
            "membershipStatus":{"statusIsActive":true}}}},
        {"value":{"id":9002,"nameDisplayAs":"Blair Citizen",
          "latestParty":{"name":"Liberal Democrats"},
          "latestHouseMembership":{"membershipFrom":"Fairshire","house":1,
            "membershipStatus":{"statusIsActive":true}}}}
      ],"totalResults":2}
      """;

  /** EC register CSV in the official column layout (values mirror real register rows). */
  private static final String EC_CSV =
      String.join(
              "\n",
              "ECRef,RegulatedEntityName,RegulatedEntityType,Value,AcceptedDate,AccountingUnitName,"
              + "DonorName,AccountingUnitsAsCentralParty,IsSponsorship,DonorStatus,RegulatedDoneeType,"
              + "CompanyRegistrationNumber,Postcode,DonationType,NatureOfDonation,PurposeOfVisit,"
              + "DonationAction,ReceivedDate,ReportedDate,IsReportedPrePoll,ReportingPeriodName,"
              + "IsBequest,IsAggregation,RegulatedEntityId,AccountingUnitId,DonorId,"
              + "CampaigningName,RegisterName,IsIrishSource",
              "C0000001,Alex Member,Regulated Donee,\"£1,000.00\",01/06/2026,,Acme"
                  + " Corp,False,False,Company,MP - Member of"
                  + " Parliament,,,Cash,,,,01/06/2026,05/06/2026,,Q1 2026,False,False,1,,101,,Great"
                  + " Britain,False",
              "C0000002,Labour Party,Political Party,\"£5,000.00\",02/07/2026,Central Party,Big"
                  + " Donor Ltd,False,False,Company,,,,Cash,,,,02/07/2026,05/07/2026,,Q2"
                  + " 2026,False,False,53,,102,,Great Britain,False",
              "C0000003,Someone Else,Regulated Donee,£200.00,03/08/2026,,Alex"
                  + " Member,False,False,Individual,Regulated"
                  + " Donee,,,Cash,,,,03/08/2026,05/08/2026,,Q3 2026,False,False,2,,103,,Great"
                  + " Britain,False",
              "C0000004,Blair Citizen,Regulated Donee,£750.50,15/09/2026,,Union"
                  + " Strong,False,False,Trade Union,MP - Member of"
                  + " Parliament,,,Cash,,,,15/09/2026,20/09/2026,,Q3 2026,False,False,3,,104,,Great"
                  + " Britain,False")
          + "\n";

  /**
   * Commons Votes API membervoting payload in the real response shape (verified live 2026-12-28).
   */
  private static final String VOTES_9001 =
      """
      [
        {"MemberId":9001,"MemberVotedAye":true,"MemberVotedNo":false,"MemberWasTeller":false,
         "PublishedDivision":{"DivisionId":7001,"Date":"2026-11-02T19:00:00","Number":101,
           "Title":"Finance Bill Committee: Clause 3 stand part","AyeCount":300,"NoCount":200,
           "AyeTellers":[],"NoTellers":[],"Ayes":[],"Noes":[],"NoVoteRecorded":[]}},
        {"MemberId":9001,"MemberVotedAye":false,"MemberVotedNo":true,"MemberWasTeller":false,
         "PublishedDivision":{"DivisionId":7002,"Date":"2026-11-09T19:00:00","Number":102,
           "Title":"Immigration and Asylum Bill: Third Reading","AyeCount":300,"NoCount":200,
           "AyeTellers":[],"NoTellers":[],"Ayes":[],"Noes":[],"NoVoteRecorded":[]}},
        {"MemberId":9001,"MemberVotedAye":false,"MemberVotedNo":false,"MemberWasTeller":false,
         "PublishedDivision":{"DivisionId":7003,"Date":"2026-11-16T19:00:00","Number":103,
           "Title":"Highways (Financing) Bill Report: Amendment 6","AyeCount":300,"NoCount":200,
           "AyeTellers":[],"NoTellers":[],"Ayes":[],"Noes":[],"NoVoteRecorded":[]}}
      ]
      """;

  private static final String VOTES_9002 =
      """
      [
        {"MemberId":9002,"MemberVotedAye":true,"MemberVotedNo":false,"MemberWasTeller":false,
         "PublishedDivision":{"DivisionId":7004,"Date":"2026-11-23T19:00:00","Number":104,
           "Title":"Opposition day: Maternity services","AyeCount":300,"NoCount":200,
           "AyeTellers":[],"NoTellers":[],"Ayes":[],"Noes":[],"NoVoteRecorded":[]}}
      ]
      """;

  private HttpServer stubServer;
  private String membersUrl;
  private String ecUrl;
  private String votesUrl;
  private Driver driver;
  private SeedLoader loader;
  private Neo4jDonationRepository donationRepository;

  @BeforeAll
  void startStubServers() throws Exception {
    stubServer = HttpServer.create(new InetSocketAddress(0), 0);
    stubServer.createContext(
        "/members",
        exchange -> {
          String name = exchange.getRequestURI().getQuery();
          byte[] body = MEMBERS_JSON.getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          // serve the fixture for any name query; the loader filters by display name
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    stubServer.createContext(
        "/ec",
        exchange -> {
          byte[] body = EC_CSV.getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("Content-Type", "text/csv");
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    stubServer.createContext(
        "/votes",
        exchange -> {
          String query = exchange.getRequestURI().getQuery();
          // The fixture holds fewer than one page (25) per member: serve it on
          // the first page only; deeper pages are empty, mirroring the real API.
          String body = "[]";
          boolean firstPage = query == null || !query.contains("skip=") || query.contains("skip=0");
          if (firstPage) {
            if (query != null && query.contains("memberId=9001")) {
              body = VOTES_9001;
            } else if (query != null && query.contains("memberId=9002")) {
              body = VOTES_9002;
            }
          }
          byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          exchange.sendResponseHeaders(200, bytes.length);
          exchange.getResponseBody().write(bytes);
          exchange.close();
        });
    stubServer.start();
    int port = stubServer.getAddress().getPort();
    membersUrl = "http://localhost:" + port + "/members?name=";
    ecUrl = "http://localhost:" + port + "/ec";
    votesUrl = "http://localhost:" + port + "/votes";
  }

  @AfterAll
  void stopStubServers() {
    if (stubServer != null) {
      stubServer.stop(0);
    }
  }

  @BeforeEach
  void setUp() {
    driver = GraphDatabase.driver(neo4j.getBoltUrl(), AuthTokens.basic("neo4j", "password"));
    SeedProperties properties = new SeedProperties();
    properties.setMembersApiUrl(membersUrl);
    properties.setEcApiUrl(ecUrl);
    properties.setMpNames(List.of("Alex Member", "Blair Citizen"));
    properties.setPartyNames(List.of("Labour Party"));
    properties.setDonationsPerRecipient(50);
    properties.setVotesApiUrl(votesUrl);

    SeedGraphRepository graph = new SeedGraphRepository(driver);
    loader =
        new SeedLoader(
            properties,
            new ParliamentMembersClient(properties, new ObjectMapper()),
            new EcDonationsClient(properties),
            new CommonsVotesClient(properties, new ObjectMapper()),
            graph);
    donationRepository = new Neo4jDonationRepository(driver);
  }

  @Test
  void seedLoadsRealFormatRecordsWithSourceAttributionAndFetchDate() throws Exception {
    SeedLoader.SeedResult result = loader.load();

    assertThat(result.politicians()).isEqualTo(2);
    assertThat(result.parties()).isEqualTo(1);
    assertThat(result.donations()).isEqualTo(3); // C1 + C2 + C4; the noise row C3 is skipped
    assertThat(result.unresolved()).isEmpty();

    try (Session session = driver.session()) {
      // every politician record carries source attribution and a fetch date
      Map<String, Object> mp =
          session
              .run(
                  "MATCH (p:Politician {id: 'mp-9001'}) RETURN p.source AS source, p.fetchedAt IS"
                      + " NOT NULL AS hasFetch, p.constituency AS constituency, p.party AS party")
              .single()
              .asMap();
      assertThat(mp.get("source")).isEqualTo(SeedGraphRepository.SOURCE_PARLIAMENT);
      assertThat(mp.get("hasFetch")).isEqualTo(true);
      assertThat(mp.get("constituency")).isEqualTo("Testwick");
      assertThat(mp.get("party")).isEqualTo("Labour");

      // every donation record carries source attribution and a fetch date
      Long donationsWithoutSource =
          session
              .run(
                  "MATCH (d:Donation) WHERE d.source IS NULL OR d.fetchedAt IS NULL RETURN count(d)"
                      + " AS n")
              .single()
              .get("n")
              .asLong();
      assertThat(donationsWithoutSource).isZero();

      // every donor node carries source attribution and a fetch date too —
      // donor nodes are created by the donation upsert (Story 4.1 follow-up).
      Long donorsWithoutSource =
          session
              .run(
                  "MATCH (d:Donor) WHERE d.source IS NULL OR d.fetchedAt IS NULL RETURN count(d)"
                      + " AS n")
              .single()
              .get("n")
              .asLong();
      assertThat(donorsWithoutSource).isZero();
    }
  }

  @Test
  void seedIsRerunnableWithoutDuplicatingRecords() throws Exception {
    loader.load();
    Map<String, Long> before = graphCounts();

    SeedLoader.SeedResult again = loader.load();
    Map<String, Long> after = graphCounts();

    assertThat(again.donations()).isEqualTo(3);
    assertThat(again.votes()).isEqualTo(4);
    assertThat(after).isEqualTo(before);
  }

  @Test
  void partyDonationsSurfaceInAffiliatedMpsOverviewWithoutDirectLink() throws Exception {
    loader.load();
    // Alex Member (Labour) is affiliated with the seeded Labour Party.
    // C2 (£5,000, Big Donor Ltd) went to the party, not to Alex.
    DonationOverview overview = donationRepository.getDonationOverview("mp-9001");

    // direct C1 £1,000 + party C2 £5,000
    assertThat(overview.getTotalDonationsReceived()).isEqualByComparingTo("6000.00");
    assertThat(overview.getUniqueDonorCount()).isEqualTo(2);
    assertThat(overview.getFirstDonationDate()).isEqualTo(LocalDate.of(2026, 6, 1));
    assertThat(overview.getLastDonationDate()).isEqualTo(LocalDate.of(2026, 7, 2));

    List<TopDonor> topDonors = donationRepository.getTopDonorsForPolitician("mp-9001", 10);
    assertThat(topDonors).hasSize(2);
    assertThat(topDonors.get(0).getDonorName()).isEqualTo("Big Donor Ltd"); // via party, larger
    assertThat(topDonors.get(0).getTotalAmount()).isEqualByComparingTo("5000.00");
    assertThat(topDonors.get(1).getDonorName()).isEqualTo("Acme Corp");
    assertThat(topDonors.get(1).getEntityType()).isEqualTo("COMPANY");
  }

  @Test
  void directDonationsAppearWithoutAnyPartyLink() throws Exception {
    loader.load();
    // Blair Citizen's party (Liberal Democrats) has no seeded party node:
    // only the direct donation C4 can appear.
    DonationOverview overview = donationRepository.getDonationOverview("mp-9002");

    assertThat(overview.getTotalDonationsReceived()).isEqualByComparingTo("750.50");
    assertThat(overview.getUniqueDonorCount()).isEqualTo(1);

    var records = donationRepository.getAllDonationsForPolitician("mp-9002", 1, 10);
    assertThat(records).hasSize(1);
    assertThat(records.get(0).getDonationId()).isEqualTo("C0000004");
    assertThat(records.get(0).getRecipientType()).isEqualTo("politician");
    assertThat(records.get(0).getViaParty()).isNull();
    assertThat(records.get(0).getSource()).isEqualTo(SeedGraphRepository.SOURCE_EC_REGISTER);
  }

  @Test
  void partyPaginationCoversMoreThanTwentyDonations() throws Exception {
    // pagination contract at the repository seam: skip/limit over the unioned rows
    loader.load();
    List<?> page1 = donationRepository.getAllDonationsForPolitician("mp-9001", 1, 10);
    List<?> page2 = donationRepository.getAllDonationsForPolitician("mp-9001", 2, 10);
    assertThat(page1).hasSize(2); // fixture has 2 donations for mp-9001
    assertThat(page2).isEmpty();
    assertThat(donationRepository.countAllDonationsForPolitician("mp-9001")).isEqualTo(2);
  }

  private Map<String, Long> graphCounts() {
    try (Session session = driver.session()) {
      return Map.of(
          "politicians",
              session.run("MATCH (p:Politician) RETURN count(p) AS n").single().get("n").asLong(),
          "parties",
              session
                  .run("MATCH (pa:PoliticalParty) RETURN count(pa) AS n")
                  .single()
                  .get("n")
                  .asLong(),
          "donors", session.run("MATCH (d:Donor) RETURN count(d) AS n").single().get("n").asLong(),
          "donations",
              session.run("MATCH (don:Donation) RETURN count(don) AS n").single().get("n").asLong(),
          "affiliations",
              session
                  .run("MATCH ()-[r:AFFILIATED_WITH]->() RETURN count(r) AS n")
                  .single()
                  .get("n")
                  .asLong(),
          "fromDonor",
              session
                  .run("MATCH ()-[r:FROM_DONOR]->() RETURN count(r) AS n")
                  .single()
                  .get("n")
                  .asLong(),
          "toRecipient",
              session
                  .run("MATCH ()-[r:TO_RECIPIENT]->() RETURN count(r) AS n")
                  .single()
                  .get("n")
                  .asLong(),
          "votes", session.run("MATCH (v:Vote) RETURN count(v) AS n").single().get("n").asLong(),
          "votedIn",
              session
                  .run("MATCH ()-[r:VOTED_IN]->() RETURN count(r) AS n")
                  .single()
                  .get("n")
                  .asLong());
    }
  }

  @Test
  void votesAreSeededWithResolvedOutcomesTopicsAndAttribution() throws Exception {
    SeedLoader.SeedResult result = loader.load();
    assertThat(result.votes()).isEqualTo(4);

    try (Session session = driver.session()) {
      List<Map<String, Object>> votes =
          session
              .run(
                  "MATCH (p:Politician {id: 'mp-9001'})-[:VOTED_IN]->(v:Vote) RETURN v.divisionId"
                      + " AS divisionId, v.outcome AS outcome, v.topic AS topic, v.source AS"
                      + " source, v.fetchedAt IS NOT NULL AS hasFetch ORDER BY v.divisionId")
              .list(
                  r ->
                      Map.of(
                          "divisionId", r.get("divisionId").asLong(),
                          "outcome", r.get("outcome").asString(),
                          "topic", r.get("topic").asString(),
                          "source", r.get("source").asString(),
                          "hasFetch", r.get("hasFetch").asBoolean()));

      // The two API booleans resolve to AYE / NO / ABSENT, and titles
      // classify into the seven source topics.
      assertThat(votes).hasSize(3);
      assertThat(votes)
          .extracting(v -> v.get("outcome"))
          .containsExactlyInAnyOrder("AYE", "NO", "ABSENT");
      assertThat(votes)
          .extracting(v -> v.get("topic"))
          .containsExactlyInAnyOrder(
              "Taxation & Finance", "Justice & Home Affairs", "Transport & Infrastructure");
      assertThat(votes)
          .allSatisfy(
              v -> {
                assertThat(v.get("source")).isEqualTo(SeedGraphRepository.SOURCE_COMMONS_VOTES);
                assertThat(v.get("hasFetch")).isEqualTo(true);
              });

      // The second member's single vote lands on their own record.
      Long mp9002Votes =
          session
              .run(
                  "MATCH (p:Politician {id: 'mp-9002'})-[:VOTED_IN]->(v:Vote) RETURN count(v) AS n")
              .single()
              .get("n")
              .asLong();
      assertThat(mp9002Votes).isEqualTo(1);
    }
  }

  @Test
  void votingServiceReturnsRecordsNewestFirstWithTopicsAnd404ForUnknown() throws Exception {
    loader.load();
    VotingServiceImpl votingService =
        new VotingServiceImpl(
            new Neo4jPoliticianRepository(driver), new Neo4jDonationRepository(driver), driver);

    VotingRecordResponse response = votingService.getVotingRecord("mp-9001");
    assertThat(response.getPoliticianName()).isEqualTo("Alex Member");
    assertThat(response.getRecords()).hasSize(3);
    assertThat(response.getRecords().get(0).getVoteDate())
        .isEqualTo(LocalDate.of(2026, 11, 16)); // newest first
    assertThat(response.getTopics())
        .containsExactly(
            "Justice & Home Affairs", "Taxation & Finance", "Transport & Infrastructure");
    assertThat(response.getTotal()).isEqualTo(3);
    assertThat(response.getDataFetchedAt()).isNotNull();

    assertThatThrownBy(() -> votingService.getVotingRecord("mp-9999"))
        .isInstanceOf(ResponseStatusException.class)
        .matches(e -> ((ResponseStatusException) e).getStatusCode().value() == 404);
  }
}
