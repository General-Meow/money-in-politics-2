package com.moneyinpolitics.webofpolitics.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Parsing of the Commons Votes API membervoting payload (Story 3.1). The
 * fixture mirrors the real response shape verified live 2026-12-28: the two
 * booleans MemberVotedAye/MemberVotedNo cannot distinguish No from Absent,
 * so neither-true resolves to ABSENT.
 */
class CommonsVotesClientParsingTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String ITEM_AYE = """
            {"MemberId":4356,"MemberVotedAye":true,"MemberVotedNo":false,"MemberWasTeller":false,
             "PublishedDivision":{"DivisionId":2530,"Date":"2026-12-14T19:41:00",
               "Title":"Finance Bill Committee: Clause 3 stand part","AyeCount":155,"NoCount":302}}
            """;

    private static final String ITEM_NO = """
            {"MemberId":4356,"MemberVotedAye":false,"MemberVotedNo":true,"MemberWasTeller":false,
             "PublishedDivision":{"DivisionId":2529,"Date":"2026-12-14T19:30:00",
               "Title":"Highways (Financing) Bill: Amendment 72","AyeCount":102,"NoCount":300}}
            """;

    private static final String ITEM_ABSENT = """
            {"MemberId":4356,"MemberVotedAye":false,"MemberVotedNo":false,"MemberWasTeller":false,
             "PublishedDivision":{"DivisionId":2500,"Date":"2026-12-01T19:00:00",
               "Title":"Opposition day: Welfare","AyeCount":200,"NoCount":100}}
            """;

    @Test
    void resolvesOutcomeFromTheTwoBooleans() throws Exception {
        assertThat(CommonsVotesClient.outcomeOf(MAPPER.readTree(ITEM_AYE)))
                .isEqualTo(CommonsVotesClient.OUTCOME_AYE);
        assertThat(CommonsVotesClient.outcomeOf(MAPPER.readTree(ITEM_NO)))
                .isEqualTo(CommonsVotesClient.OUTCOME_NO);
    }

    @Test
    void neitherBooleanMeansAbsent() throws Exception {
        assertThat(CommonsVotesClient.outcomeOf(MAPPER.readTree(ITEM_ABSENT)))
                .isEqualTo(CommonsVotesClient.OUTCOME_ABSENT);
    }

    @Test
    void parsesDivisionIdTitleAndDate() throws Exception {
        CommonsVotesClient.MemberVote vote = CommonsVotesClient.parseVote(MAPPER.readTree(ITEM_AYE));
        assertThat(vote.memberId()).isEqualTo(4356);
        assertThat(vote.divisionId()).isEqualTo(2530);
        assertThat(vote.title()).isEqualTo("Finance Bill Committee: Clause 3 stand part");
        assertThat(vote.date()).isEqualTo(LocalDate.of(2026, 12, 14));
        assertThat(vote.outcome()).isEqualTo(CommonsVotesClient.OUTCOME_AYE);
    }

    @Test
    void unparseableOrMissingDateIsNull() {
        assertThat(CommonsVotesClient.parseDate("")).isNull();
        assertThat(CommonsVotesClient.parseDate(null)).isNull();
        assertThat(CommonsVotesClient.parseDate("not-a-date")).isNull();
        assertThat(CommonsVotesClient.parseDate("2026-12-14T19:41:00"))
                .isEqualTo(LocalDate.of(2026, 12, 14));
    }
}
