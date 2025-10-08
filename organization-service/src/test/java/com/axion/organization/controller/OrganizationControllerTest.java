package com.axion.organization.controller;

import com.axion.common.enums.UserRole;
import com.axion.organization.model.Organization;
import com.axion.organization.repository.OrganizationRepository;
import com.axion.organization.util.RequestUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Mostly AI generated

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class OrganizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrganizationRepository organizationRepository;

    @MockBean
    private RequestUserProvider requestUserProvider;

    private Organization testOrg;

    @BeforeEach
    void setup() {
        organizationRepository.deleteAll();

        Organization org = new Organization();
        org.setOrganizationName("Axion Ltd");
        org.setNormalizedOrganizationName("axion");
        org.setRegistryNumber("REG12345");
        org.setContactEmail("info@axion.com");
        org.setCompanySize(100);
        org.setYearFounded(2018);

        testOrg = organizationRepository.save(org);

        // RequestUserProvider mock admin
        when(requestUserProvider.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
    }

    @Test
    public void testGetAllOrganizations() throws Exception {
        mockMvc.perform(get("/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].organizationName").value("Axion Ltd"));
    }

    @Test
    public void testGetOrganizationByRegistryNumber() throws Exception {
        mockMvc.perform(get("/organizations/registry/REG12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName").value("Axion Ltd"));
    }

    @Test
    public void testCreateOrganization() throws Exception {
        String json = """
            {
                "organizationName": "Beta Corp",
                "normalizedOrganizationName": "beta",
                "registryNumber": "REG67890",
                "contactEmail": "contact@beta.com",
                "companySize": 50,
                "yearFounded": 2020
            }
        """;

        mockMvc.perform(post("/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.organizationName").value("Beta Corp"));

        assertThat(organizationRepository.findByRegistryNumber("REG67890")).isPresent();
    }

    @Test
    public void testDeleteOrganization() throws Exception {
        mockMvc.perform(delete("/organizations/" + testOrg.getId()))
                .andExpect(status().isNoContent());

        assertThat(organizationRepository.findById(testOrg.getId())).isEmpty();
    }
}
