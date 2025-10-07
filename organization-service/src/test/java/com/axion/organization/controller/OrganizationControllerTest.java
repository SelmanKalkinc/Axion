package com.axion.organization.controller;

import com.axion.organization.repository.OrganizationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
public class OrganizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrganizationRepository organizationRepository;

    @BeforeEach
    void cleanDatabase() {
        organizationRepository.deleteAll();
    }

    @Test
    public void testHealthzEndpoint() throws Exception {
        mockMvc.perform(get("/healthz"))
                .andExpect(status().isOk());
    }

    @Test
    public void testCreateAndGetOrganization() throws Exception {
        String json = """
            {
                "organizationName": "axion Ltd",
                "normalizedOrganizationName": "axion",
                "registryNumber": "REG12345",
                "contactEmail": "info@axion.com",
                "companySize": 100,
                "yearFounded": 2018
            }
        """;

        mockMvc.perform(post("/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertThat(organizationRepository.findByRegistryNumber("REG12345")).isPresent();

        mockMvc.perform(get("/organizations/registry/REG12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName").value("axion Ltd"));
    }
}
