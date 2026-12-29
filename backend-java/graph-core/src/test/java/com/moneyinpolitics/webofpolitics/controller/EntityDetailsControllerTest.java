package com.moneyinpolitics.webofpolitics.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.EntityConnection;
import com.moneyinpolitics.webofpolitics.dto.EntityProfile;
import com.moneyinpolitics.webofpolitics.service.EntityService;

/**
 * API contract test for the Story 4.1 entity profile endpoint: the response
 * shape the entity detail page consumes, and the unknown-entity 404.
 */
@WebMvcTest(controllers = EntityDetailsController.class)
@AutoConfigureMockMvc(addFilters = false)
class EntityDetailsControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean EntityService entityService;

    private EntityProfile sampleProfile() {
        EntityProfile profile = new EntityProfile();
        profile.setEntityId("donor-ec-1");
        profile.setName("Acme Corp");
        profile.setEntityType("COMPANY");
        profile.setDonorStatus("Limited Company");
        profile.setSource("Electoral Commission donations register");
        profile.setSourceFetchedAt("2026-01-01T00:00:00Z");
        EntityConnection connection = new EntityConnection();
        connection.setEntityId("mp-4356");
        connection.setEntityName("Alex Member");
        connection.setEntityType("POLITICIAN");
        connection.setRelationshipType("donation");
        profile.setConnections(List.of(connection));
        profile.setExternalLinks(List.of());
        return profile;
    }

    @Test
    void profileReturnsEntityShape() throws Exception {
        when(entityService.getEntityProfile("company", "donor-ec-1")).thenReturn(sampleProfile());

        mockMvc.perform(get("/api/entities/profile/company/donor-ec-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entityId").value("donor-ec-1"))
                .andExpect(jsonPath("$.name").value("Acme Corp"))
                .andExpect(jsonPath("$.entityType").value("COMPANY"))
                .andExpect(jsonPath("$.donorStatus").value("Limited Company"))
                .andExpect(jsonPath("$.source").value("Electoral Commission donations register"))
                .andExpect(jsonPath("$.sourceFetchedAt").value("2026-01-01T00:00:00Z"))
                .andExpect(jsonPath("$.connections[0].entityId").value("mp-4356"))
                .andExpect(jsonPath("$.connections[0].relationshipType").value("donation"))
                .andExpect(jsonPath("$.externalLinks").isArray());
    }

    @Test
    void unknownEntityReturnsNotFound() throws Exception {
        when(entityService.getEntityProfile(anyString(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found"));

        mockMvc.perform(get("/api/entities/profile/company/donor-nope"))
                .andExpect(status().isNotFound());
    }

    @Test
    void blankEntityIdReturnsBadRequest() throws Exception {
        when(entityService.getEntityProfile(anyString(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "id required"));

        mockMvc.perform(get("/api/entities/profile/company/%20"))
                .andExpect(status().isBadRequest());
    }
}