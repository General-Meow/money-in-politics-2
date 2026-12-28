package com.moneyinpolitics.webofpolitics.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.moneyinpolitics.webofpolitics.dto.ConnectionGraphData;
import com.moneyinpolitics.webofpolitics.dto.DonationRecord;
import com.moneyinpolitics.webofpolitics.dto.DonationsPage;
import com.moneyinpolitics.webofpolitics.dto.NodeData;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.model.PoliticianDetail;
import com.moneyinpolitics.webofpolitics.service.PoliticianService;

/**
 * Search and donations API contract tests (Story 1.1 verification:
 * "Automated test at the search API" / "at the donations API").
 */
@WebMvcTest(controllers = PoliticianController.class)
@AutoConfigureMockMvc(addFilters = false)
class PoliticianControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean PoliticianService politicianService;

    @Test
    void searchReturnsArrayOfSummaries() throws Exception {
        when(politicianService.searchByQuery("Streeting")).thenReturn(List.of(
                new PoliticianSummary("mp-4504", "Wes Streeting", "Member of Parliament",
                        "Ilford North", "Labour", "Westminster")));

        mockMvc.perform(get("/api/politicians/search").param("query", "Streeting"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("mp-4504"))
                .andExpect(jsonPath("$[0].name").value("Wes Streeting"))
                .andExpect(jsonPath("$[0].party").value("Labour"))
                .andExpect(jsonPath("$[0].constituency").value("Ilford North"))
                .andExpect(jsonPath("$[0].jurisdiction").value("Westminster"));
    }

    @Test
    void searchForNoMatchReturnsEmptyArray() throws Exception {
        when(politicianService.searchByQuery("zzz-no-such-person")).thenReturn(List.of());
        mockMvc.perform(get("/api/politicians/search").param("query", "zzz-no-such-person"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void detailsIncludeDonationSummaryFields() throws Exception {
        PoliticianDetail detail = new PoliticianDetail();
        detail.setId("mp-4504");
        detail.setSummary(new PoliticianSummary("mp-4504", "Wes Streeting", "Member of Parliament",
                "Ilford North", "Labour", "Westminster"));
        detail.setTotalDonationsReceived(new BigDecimal("74250.00"));
        detail.setUniqueDonorCount(12);
        detail.setTopDonors(List.of());
        when(politicianService.getDetails("mp-4504")).thenReturn(detail);

        mockMvc.perform(get("/api/politicians/mp-4504"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.name").value("Wes Streeting"))
                .andExpect(jsonPath("$.totalDonationsReceived").value(74250.00))
                .andExpect(jsonPath("$.uniqueDonorCount").value(12));
    }

    @Test
    void donationsEndpointDefaultsToPage1Size15() throws Exception {
        DonationRecord record = new DonationRecord();
        record.setDonationId("C0841854");
        record.setDonorName("Francesca Perrin");
        record.setAmount(new BigDecimal("10000.00"));
        record.setDonorStatus("Individual");
        record.setEntityType("INDIVIDUAL");
        when(politicianService.getDonationsPage(eq("mp-4504"), eq(1), eq(15)))
                .thenReturn(new DonationsPage(List.of(record), 74, 1, 15));

        mockMvc.perform(get("/api/politicians/mp-4504/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donations[0].donationId").value("C0841854"))
                .andExpect(jsonPath("$.donations[0].amount").value(10000.00))
                .andExpect(jsonPath("$.total").value(74))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(15))
                .andExpect(jsonPath("$.totalPages").value(5));
    }

    @Test
    void connectionsEndpointReturnsCenterAndImmediateConnections() throws Exception {
        NodeData donor = new NodeData();
        donor.setEntityId("donor-1");
        donor.setName("First Donor");
        donor.setEntityType("COMPANY");
        donor.setRelationshipType("donor");
        donor.setPriority(1);
        ConnectionGraphData graph = new ConnectionGraphData();
        graph.setCenterNodeId("mp-4504");
        graph.setCenterEntityName("Wes Streeting");
        graph.addImmediateConnection(donor);
        when(politicianService.getQuickConnectionGraph("mp-4504")).thenReturn(graph);

        mockMvc.perform(get("/api/politicians/mp-4504/connections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.centerNodeId").value("mp-4504"))
                .andExpect(jsonPath("$.centerEntityName").value("Wes Streeting"))
                .andExpect(jsonPath("$.immediateConnections[0].name").value("First Donor"))
                .andExpect(jsonPath("$.immediateConnections[0].relationshipType").value("donor"))
                .andExpect(jsonPath("$.immediateConnections[0].priority").value(1));
    }

    @Test
    void donationsEndpointPassesThroughPageAndSize() throws Exception {
        when(politicianService.getDonationsPage(eq("mp-4504"), eq(3), eq(20)))
                .thenReturn(new DonationsPage(List.of(), 74, 3, 20));
        mockMvc.perform(get("/api/politicians/mp-4504/donations")
                        .param("page", "3").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(3))
                .andExpect(jsonPath("$.size").value(20));
    }
}