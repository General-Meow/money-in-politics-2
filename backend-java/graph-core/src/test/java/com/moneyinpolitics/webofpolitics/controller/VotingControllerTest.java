package com.moneyinpolitics.webofpolitics.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.VotingRecord;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.service.VotingService;

/**
 * API contract test for the Story 3.1 voting-record endpoint: the response
 * shape the detail page consumes (records with resolved outcomes, distinct
 * topics for the filter, provenance fetch date) and the 404 path.
 */
@WebMvcTest(controllers = VotingAnalysisController.class)
@AutoConfigureMockMvc(addFilters = false)
class VotingControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean VotingService votingService;

    @Test
    void recordsReturnResponseShape() throws Exception {
        VotingRecordResponse response = new VotingRecordResponse();
        response.setPoliticianId("mp-4356");
        response.setPoliticianName("Angela Rayner");
        response.setRecords(List.of(
                new VotingRecord(2530, "Finance Bill Committee: Clause 3 stand part",
                        "Taxation & Finance", "NO", LocalDate.of(2026, 12, 14)),
                new VotingRecord(2500, "Opposition day: Welfare",
                        "Health & Social Care", "ABSENT", LocalDate.of(2026, 12, 1))));
        response.setTopics(List.of("Health & Social Care", "Taxation & Finance"));
        response.setTotal(2);
        response.setDataFetchedAt(LocalDate.of(2026, 12, 28));
        when(votingService.getVotingRecord("mp-4356")).thenReturn(response);

        mockMvc.perform(get("/api/voting/records/mp-4356"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.politicianId").value("mp-4356"))
                .andExpect(jsonPath("$.politicianName").value("Angela Rayner"))
                .andExpect(jsonPath("$.records.length()").value(2))
                .andExpect(jsonPath("$.records[0].outcome").value("NO"))
                .andExpect(jsonPath("$.records[0].topic").value("Taxation & Finance"))
                .andExpect(jsonPath("$.records[0].voteDate").value("2026-12-14"))
                .andExpect(jsonPath("$.records[1].outcome").value("ABSENT"))
                .andExpect(jsonPath("$.topics.length()").value(2))
                .andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void unknownPoliticianIs404() throws Exception {
        when(votingService.getVotingRecord("mp-0000"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Politician not found: mp-0000"));

        mockMvc.perform(get("/api/voting/records/mp-0000"))
                .andExpect(status().isNotFound());
    }
}
