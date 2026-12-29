package com.moneyinpolitics.webofpolitics.seed;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Topic classification rules (Story 3.1): real Commons division titles land
 * in the seven source topics; unmatched titles fall under Other; short
 * keywords never match inside unrelated words.
 */
class VoteTopicsTest {

    @Test
    void classifiesRealDivisionTitlesIntoSourceTopics() {
        assertThat(VoteTopics.classify("Finance Bill Committee: Clause 3 stand part"))
                .isEqualTo("Taxation & Finance");
        assertThat(VoteTopics.classify("Budget Resolution No. 86: High value council tax surcharge"))
                .isEqualTo("Taxation & Finance");
        assertThat(VoteTopics.classify("Visitor Levy (England) Bill Second Reading"))
                .isEqualTo("Taxation & Finance");
        assertThat(VoteTopics.classify("Immigration and Asylum Bill: Third Reading"))
                .isEqualTo("Justice & Home Affairs");
        assertThat(VoteTopics.classify("Opposition day: Maternity services"))
                .isEqualTo("Health & Social Care");
        assertThat(VoteTopics.classify("Opposition day: Welfare"))
                .isEqualTo("Health & Social Care");
        assertThat(VoteTopics.classify("Housing (Tenancy Deposit Schemes) Order 2026"))
                .isEqualTo("Housing & Planning");
        assertThat(VoteTopics.classify("Draft Private Rented Sector Database Regulations 2026"))
                .isEqualTo("Housing & Planning");
        assertThat(VoteTopics.classify("Highways (Financing) Bill Report: Amendment 6"))
                .isEqualTo("Transport & Infrastructure");
        assertThat(VoteTopics.classify("Railways Bill: Carry-over extension (Motion)"))
                .isEqualTo("Transport & Infrastructure");
        assertThat(VoteTopics.classify("Civil Aviation (Consumer Protection and Regulatory Reform) Bill"))
                .isEqualTo("Transport & Infrastructure");
    }

    @Test
    void unmatchedTitlesFallUnderOther() {
        assertThat(VoteTopics.classify("European Partnership Bill: Second Reading"))
                .isEqualTo("Other");
        assertThat(VoteTopics.classify("Sporting Events Bill [Lords] Report: Amendment 8"))
                .isEqualTo("Other");
        assertThat(VoteTopics.classify("Restoration and renewal of the Palace of Westminster"))
                .isEqualTo("Other");
        assertThat(VoteTopics.classify("Opposition day: Employers")).isEqualTo("Other");
        assertThat(VoteTopics.classify(null)).isEqualTo("Other");
        assertThat(VoteTopics.classify("")).isEqualTo("Other");
    }

    @Test
    void shortKeywordsDoNotMatchInsideOtherWords() {
        // "private" must not match a taxation "vat" keyword.
        assertThat(VoteTopics.classify("Private Rented Sector Database"))
                .isEqualTo("Housing & Planning");
        assertThat(VoteTopics.classify("Bus Services Bill"))
                .isEqualTo("Transport & Infrastructure");
        assertThat(VoteTopics.classify("Business and Work Bill")).isEqualTo("Other");
    }
}
