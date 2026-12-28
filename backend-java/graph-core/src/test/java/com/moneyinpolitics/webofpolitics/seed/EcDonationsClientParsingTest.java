package com.moneyinpolitics.webofpolitics.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Parsing tests for the Electoral Commission register CSV format
 * (quoted £-formatted amounts, dd/MM/yyyy dates, UTF-8 BOM) and the
 * party-name normalisation used for party–politician affiliation.
 */
class EcDonationsClientParsingTest {

    private static final String HEADER =
            "ECRef,RegulatedEntityName,RegulatedEntityType,Value,AcceptedDate,AccountingUnitName,"
            + "DonorName,AccountingUnitsAsCentralParty,IsSponsorship,DonorStatus,RegulatedDoneeType,"
            + "CompanyRegistrationNumber,Postcode,DonationType,NatureOfDonation,PurposeOfVisit,"
            + "DonationAction,ReceivedDate,ReportedDate,IsReportedPrePoll,ReportingPeriodName,"
            + "IsBequest,IsAggregation,RegulatedEntityId,AccountingUnitId,DonorId,CampaigningName,"
            + "RegisterName,IsIrishSource";

    @Test
    void parsesQuotedAmountsDatesAndBom() throws Exception {
        String csv = "\uFEFF" + HEADER + "\n"
                + "C0850140,Labour Housing Group,Regulated Donee,\"£16,800.00\",01/12/2026,,Homes for Britain Ltd,False,True,Company,MP - Member of Parliament,14724694,W1S 4PW,Cash,,,,01/12/2026,02/12/2026,,December 2026,False,False,18525,,105321,,Great Britain,False\n";

        List<EcDonationsClient.EcDonation> donations = EcDonationsClient.parseCsv(csv);

        assertThat(donations).hasSize(1);
        EcDonationsClient.EcDonation d = donations.get(0);
        assertThat(d.ecRef()).isEqualTo("C0850140");
        assertThat(d.amount()).isEqualByComparingTo(new BigDecimal("16800.00"));
        assertThat(d.acceptedDate()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(d.donorName()).isEqualTo("Homes for Britain Ltd");
        assertThat(d.donorStatus()).isEqualTo("Company");
        assertThat(d.recipientType()).isEqualTo("MP - Member of Parliament");
    }

    @Test
    void skipsRowsWithoutEcRefAndHandlesEmptyValues() throws Exception {
        String csv = HEADER + "\n"
                + ",No Ref,Regulated Donee,,not-a-date,,No Donor,False,False,,,,,,,,,,,,,,False,False,,,,,,False\n";
        assertThat(EcDonationsClient.parseCsv(csv)).isEmpty();
    }

    @Test
    void amountAndDateParsingRejectGarbage() {
        assertThat(EcDonationsClient.parseAmount("£1,234.56")).isEqualByComparingTo("1234.56");
        assertThat(EcDonationsClient.parseAmount("")).isNull();
        assertThat(EcDonationsClient.parseAmount(null)).isNull();
        assertThat(EcDonationsClient.parseAmount("not money")).isNull();
        assertThat(EcDonationsClient.parseDate("01/12/2026")).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(EcDonationsClient.parseDate("2026-12-01")).isNull(); // ISO is NOT the register format
        assertThat(EcDonationsClient.parseDate("")).isNull();
    }

    @Test
    void partyNormalisationMatchesAffiliations() {
        assertThat(SeedLoader.normaliseParty("Labour (Co-op)")).isEqualTo("labour");
        assertThat(SeedLoader.normaliseParty("Labour Party")).isEqualTo("labour");
        assertThat(SeedLoader.normaliseParty("Labour")).isEqualTo("labour");
        assertThat(SeedLoader.normaliseParty("Liberal Democrats")).isEqualTo("liberal democrats");
        assertThat(SeedLoader.normaliseParty("Scottish National Party")).isEqualTo("scottish national");
        assertThat(SeedLoader.normaliseParty(null)).isEmpty();
    }

    @Test
    void donorIdPrefersEcIdThenNameSlug() {
        assertThat(SeedGraphRepository.donorId("105321", "Someone")).isEqualTo("donor-ec-105321");
        assertThat(SeedGraphRepository.donorId("", "Acme Corp")).isEqualTo("donor-name-acme-corp");
        assertThat(SeedGraphRepository.donorId(null, "Acme Corp")).isEqualTo("donor-name-acme-corp");
    }

    @Test
    void entityTypeMappingCoversTicketBadges() {
        assertThat(SeedGraphRepository.mapEntityType("Company")).isEqualTo("COMPANY");
        assertThat(SeedGraphRepository.mapEntityType("Individual")).isEqualTo("INDIVIDUAL");
        assertThat(SeedGraphRepository.mapEntityType("Political Party")).isEqualTo("POLITICAL_PARTY");
        assertThat(SeedGraphRepository.mapEntityType("Trade Union")).isEqualTo("DONOR");
        assertThat(SeedGraphRepository.mapEntityType(null)).isEqualTo("DONOR");
    }
}