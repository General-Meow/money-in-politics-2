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
import org.springframework.test.web.servlet.MockMvc;

import com.moneyinpolitics.webofpolitics.model.GraphData;
import com.moneyinpolitics.webofpolitics.service.GraphService;

/**
 * API contract test for the Story 2.1 exploration endpoint: the response
 * shape the exploration view consumes (centre, nodes, dated edges).
 */
@WebMvcTest(controllers = GraphController.class)
@AutoConfigureMockMvc(addFilters = false)
class GraphControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean GraphService graphService;

    @Test
    void exploreReturnsGraphShape() throws Exception {
        GraphData data = new GraphData();
        data.setCenterNodeId("mp-4356");
        data.setCenterEntityName("Angela Rayner");
        data.addNode(new GraphData.NodeData("mp-4356", "Angela Rayner", "POLITICIAN"));
        data.addNode(new GraphData.NodeData("donor-1", "Acme Corp", "COMPANY"));
        data.addEdge(new GraphData.EdgeData("donor-1", "mp-4356", "donation", LocalDate.of(2025, 9, 1)));
        when(graphService.exploreGraph("mp-4356")).thenReturn(data);

        mockMvc.perform(get("/api/graph/explore/mp-4356"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.centerNodeId").value("mp-4356"))
                .andExpect(jsonPath("$.centerEntityName").value("Angela Rayner"))
                .andExpect(jsonPath("$.nodes.length()").value(2))
                .andExpect(jsonPath("$.edges[0].relationshipType").value("donation"))
                .andExpect(jsonPath("$.edges[0].startDate").value("2025-09-01"));
    }
}
