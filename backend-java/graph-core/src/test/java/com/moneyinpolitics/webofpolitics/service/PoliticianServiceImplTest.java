package com.moneyinpolitics.webofpolitics.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.ConnectionGraphData;
import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.DonationRecord;
import com.moneyinpolitics.webofpolitics.dto.DonationsPage;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.model.PoliticianDetail;
import com.moneyinpolitics.webofpolitics.repository.DonationRepository;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import com.moneyinpolitics.webofpolitics.service.impl.PoliticianServiceImpl;

/**
 * Unit tests for the politician service (Story 1.1): search contract,
 * detail assembly, and the FR-2 pagination rules (10-20 items per page).
 */
@ExtendWith(MockitoExtension.class)
class PoliticianServiceImplTest {

    @Mock PoliticianRepository politicianRepository;
    @Mock DonationRepository donationRepository;
    // Driver is only used by getConnections/getQuickConnectionGraph (later stories);
    // it is deliberately not mocked here — Mockito cannot mock it on this JDK, and
    // the constructor tolerates null for the methods under test.

    @InjectMocks PoliticianServiceImpl service;

    private PoliticianSummary summary(String id) {
        return new PoliticianSummary(id, "Test Person", "Member of Parliament",
                "Testwick", "Labour", "Westminster");
    }

    @Test
    void searchTrimsQueryAndDelegates() {
        when(politicianRepository.findByPartialNameOrConstituency("Smith"))
                .thenReturn(List.of(summary("mp-1")));
        List<PoliticianSummary> results = service.searchByQuery("  Smith  ");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Test Person");
    }

    @Test
    void searchWithBlankQueryReturnsEmptyWithoutHittingRepository() {
        assertThat(service.searchByQuery("   ")).isEmpty();
        assertThat(service.searchByQuery(null)).isEmpty();
    }

    @Test
    void detailsAssembleSummaryOverviewAndTopDonors() {
        when(politicianRepository.findById("mp-1")).thenReturn(summary("mp-1"));
        DonationOverview overview = new DonationOverview();
        overview.setTotalDonationsReceived(new BigDecimal("1234.56"));
        overview.setUniqueDonorCount(3);
        overview.setFirstDonationDate(LocalDate.of(2026, 1, 5));
        overview.setLastDonationDate(LocalDate.of(2026, 11, 20));
        when(donationRepository.getDonationOverview("mp-1")).thenReturn(overview);
        when(donationRepository.getTopDonorsForPolitician("mp-1", 10)).thenReturn(List.of());

        PoliticianDetail detail = service.getDetails("mp-1");

        assertThat(detail.getSummary().getConstituency()).isEqualTo("Testwick");
        assertThat(detail.getTotalDonationsReceived()).isEqualByComparingTo("1234.56");
        assertThat(detail.getUniqueDonorCount()).isEqualTo(3);
        assertThat(detail.getFirstDonationDate()).isEqualTo(LocalDate.of(2026, 1, 5));
        assertThat(detail.getLastDonationDate()).isEqualTo(LocalDate.of(2026, 11, 20));
    }

    @Test
    void detailsForUnknownPoliticianIs404() {
        when(politicianRepository.findById("nope")).thenReturn(null);
        assertThatThrownBy(() -> service.getDetails("nope"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void donationsPageClampsSizeToThe10To20Contract() {
        when(politicianRepository.findById("mp-1")).thenReturn(summary("mp-1"));
        when(donationRepository.countAllDonationsForPolitician("mp-1")).thenReturn(45L);
        when(donationRepository.getAllDonationsForPolitician(eq("mp-1"), eq(1), eq(10)))
                .thenReturn(List.of(new DonationRecord()));

        // below the minimum -> 10
        DonationsPage small = service.getDonationsPage("mp-1", 1, 3);
        assertThat(small.getSize()).isEqualTo(10);
        assertThat(small.getTotalPages()).isEqualTo(5); // 45 / 10 rounded up

        // above the maximum -> 20
        DonationsPage large = service.getDonationsPage("mp-1", 1, 50);
        assertThat(large.getSize()).isEqualTo(20);
        assertThat(large.getTotalPages()).isEqualTo(3); // 45 / 20 rounded up
    }

    @Test
    void donationsPageDefaultsAndOutOfRangeBehaviour() {
        when(politicianRepository.findById("mp-1")).thenReturn(summary("mp-1"));
        when(donationRepository.countAllDonationsForPolitician("mp-1")).thenReturn(25L);
        when(donationRepository.getAllDonationsForPolitician(eq("mp-1"), eq(1), eq(15)))
                .thenReturn(List.of(new DonationRecord(), new DonationRecord()));

        DonationsPage page = service.getDonationsPage("mp-1", 1, 15);
        assertThat(page.getPage()).isEqualTo(1);
        assertThat(page.getSize()).isEqualTo(15);
        assertThat(page.getTotal()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(2);

        // page beyond the end -> empty items, but honest totals
        DonationsPage beyond = service.getDonationsPage("mp-1", 9, 15);
        assertThat(beyond.getDonations()).isEmpty();
        assertThat(beyond.getTotal()).isEqualTo(25);
    }

    @Test
    void donationsPageForUnknownPoliticianIs404() {
        when(politicianRepository.findById("nope")).thenReturn(null);
        assertThatThrownBy(() -> service.getDonationsPage("nope", 1, 15))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void quickConnectionGraphReturnsAllDonorConnectionsWithPriority() {
        when(politicianRepository.findById("mp-1")).thenReturn(summary("mp-1"));
        TopDonor first = new TopDonor();
        first.setDonorId("donor-1");
        first.setDonorName("First Donor");
        first.setEntityType("COMPANY");
        TopDonor second = new TopDonor();
        second.setDonorId("donor-2");
        second.setDonorName("Second Donor");
        second.setEntityType("INDIVIDUAL");
        // Driver is null in this unit test, so no party/family rows are
        // queried — the donor path is what is asserted here.
        when(donationRepository.getTopDonorsForPolitician("mp-1", 10))
                .thenReturn(List.of(first, second));

        ConnectionGraphData graph = service.getQuickConnectionGraph("mp-1");

        assertThat(graph.getCenterNodeId()).isEqualTo("mp-1");
        assertThat(graph.getCenterEntityName()).isEqualTo("Test Person");
        // No 5-cap: every donor connection is returned, in priority order.
        assertThat(graph.getImmediateConnections()).hasSize(2);
        assertThat(graph.getImmediateConnections().get(0).getName()).isEqualTo("First Donor");
        assertThat(graph.getImmediateConnections().get(0).getRelationshipType()).isEqualTo("donor");
        assertThat(graph.getImmediateConnections().get(0).getPriority()).isEqualTo(1);
        assertThat(graph.getImmediateConnections().get(1).getPriority()).isEqualTo(2);
    }

    @Test
    void quickConnectionGraphForUnknownPoliticianIs404() {
        when(politicianRepository.findById("nope")).thenReturn(null);
        assertThatThrownBy(() -> service.getQuickConnectionGraph("nope"))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void negativePageIsTreatedAsFirstPage() {
        when(politicianRepository.findById("mp-1")).thenReturn(summary("mp-1"));
        when(donationRepository.countAllDonationsForPolitician("mp-1")).thenReturn(5L);
        when(donationRepository.getAllDonationsForPolitician(eq("mp-1"), eq(1), anyInt()))
                .thenReturn(List.of());
        DonationsPage page = service.getDonationsPage("mp-1", -3, 15);
        assertThat(page.getPage()).isEqualTo(1);
    }
}