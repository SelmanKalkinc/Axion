package com.axion.organization.service;

import com.axion.common.dto.OrganizationDTO;
import com.axion.common.enums.UserRole;
import com.axion.organization.model.Organization;
import com.axion.organization.repository.OrganizationRepository;
import com.axion.organization.util.RequestUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// Mostly AI generated

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class OrganizationServiceTest {

    @Autowired
    private OrganizationService organizationService;

    @Autowired
    private OrganizationRepository organizationRepository;

    @MockBean
    private RequestUserProvider requestUserProvider;

    @BeforeEach
    void setup() {
        // Mock admin user
        Mockito.when(requestUserProvider.getCurrentUserRole()).thenReturn(UserRole.ADMIN);

        // Clear database
        organizationRepository.deleteAll();
    }

    @Test
    public void testCreateOrganization() {
        OrganizationDTO dto = new OrganizationDTO();
        dto.setOrganizationName("Axion Ltd");
        dto.setNormalizedOrganizationName("axion");
        dto.setRegistryNumber("REG12345");
        dto.setContactEmail("info@axion.com");
        dto.setCompanySize(100);
        dto.setYearFounded(2018);

        OrganizationDTO saved = organizationService.createOrganization(dto);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getOrganizationName()).isEqualTo("Axion Ltd");

        Optional<Organization> fromDb = organizationRepository.findById(saved.getId());
        assertThat(fromDb).isPresent();
        assertThat(fromDb.get().getRegistryNumber()).isEqualTo("REG12345");
    }

    @Test
    public void testGetAllOrganizations() {
        OrganizationDTO dto1 = new OrganizationDTO();
        dto1.setOrganizationName("Org1");
        dto1.setNormalizedOrganizationName("org1");
        dto1.setRegistryNumber("REG1");
        dto1.setContactEmail("org1@example.com");
        dto1.setCompanySize(50);
        dto1.setYearFounded(2010);
        organizationService.createOrganization(dto1);

        OrganizationDTO dto2 = new OrganizationDTO();
        dto2.setOrganizationName("Org2");
        dto2.setNormalizedOrganizationName("org2");
        dto2.setRegistryNumber("REG2");
        dto2.setContactEmail("org2@example.com");
        dto2.setCompanySize(75);
        dto2.setYearFounded(2015);
        organizationService.createOrganization(dto2);

        List<OrganizationDTO> all = organizationService.getAllOrganizations();
        assertThat(all).hasSize(2);
    }

    @Test
    public void testGetByRegistryNumber() {
        OrganizationDTO dto = new OrganizationDTO();
        dto.setOrganizationName("Org3");
        dto.setNormalizedOrganizationName("org3");
        dto.setRegistryNumber("REG3");
        dto.setContactEmail("org3@example.com");
        dto.setCompanySize(30);
        dto.setYearFounded(2012);

        organizationService.createOrganization(dto);

        Optional<OrganizationDTO> found = organizationService.getByRegistryNumber("REG3");
        assertThat(found).isPresent();
        assertThat(found.get().getOrganizationName()).isEqualTo("Org3");
    }

    @Test
    public void testDeleteOrganization() {
        OrganizationDTO dto = new OrganizationDTO();
        dto.setOrganizationName("Org4");
        dto.setNormalizedOrganizationName("org4");
        dto.setRegistryNumber("REG4");
        dto.setContactEmail("org4@example.com");
        dto.setCompanySize(40);
        dto.setYearFounded(2014);

        OrganizationDTO saved = organizationService.createOrganization(dto);

        organizationService.deleteOrganization(saved.getId());

        Optional<Organization> fromDb = organizationRepository.findById(saved.getId());
        assertThat(fromDb).isEmpty();
    }
}
