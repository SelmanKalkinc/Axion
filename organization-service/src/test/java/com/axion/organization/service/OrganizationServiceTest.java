package com.axion.organization.service;

import com.axion.common.dto.OrganizationDTO;
import com.axion.organization.model.Organization;
import com.axion.organization.repository.OrganizationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class OrganizationServiceTest {

    @Autowired
    private OrganizationService organizationService;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Test
    public void testCreateOrganization() {
        OrganizationDTO org = new OrganizationDTO();
        org.setOrganizationName("axion Ltd");
        org.setNormalizedOrganizationName("axion");
        org.setRegistryNumber("REG12345");
        org.setContactEmail("info@axion.com");
        org.setCompanySize(100);
        org.setYearFounded(2018);

        OrganizationDTO saved = organizationService.createOrganization(org);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getOrganizationName()).isEqualTo("axion Ltd");

        Optional<Organization> fromDb = organizationRepository.findById(saved.getId());
        assertThat(fromDb).isPresent();
        assertThat(fromDb.get().getRegistryNumber()).isEqualTo("REG12345");
    }

    @Test
    public void testGetAllOrganizations() {
        OrganizationDTO org1 = new OrganizationDTO();
        org1.setOrganizationName("Org1");
        org1.setNormalizedOrganizationName("org1");
        org1.setRegistryNumber("REG1");
        org1.setContactEmail("org1@example.com");
        org1.setCompanySize(50);
        org1.setYearFounded(2010);
        organizationService.createOrganization(org1);

        OrganizationDTO org2 = new OrganizationDTO();
        org2.setOrganizationName("Org2");
        org2.setNormalizedOrganizationName("org2");
        org2.setRegistryNumber("REG2");
        org2.setContactEmail("org2@example.com");
        org2.setCompanySize(75);
        org2.setYearFounded(2015);
        organizationService.createOrganization(org2);

        List<OrganizationDTO> all = organizationService.getAllOrganizations();
        assertThat(all).hasSize(2);
    }

    @Test
    public void testGetByRegistryNumber() {
        OrganizationDTO org = new OrganizationDTO();
        org.setOrganizationName("Org3");
        org.setNormalizedOrganizationName("org3");
        org.setRegistryNumber("REG3");
        org.setContactEmail("org3@example.com");
        org.setCompanySize(30);
        org.setYearFounded(2012);
        organizationService.createOrganization(org);

        Optional<OrganizationDTO> found = organizationService.getByRegistryNumber("REG3");
        assertThat(found).isPresent();
        assertThat(found.get().getOrganizationName()).isEqualTo("Org3");
    }

    @Test
    public void testDeleteOrganization() {
        OrganizationDTO org = new OrganizationDTO();
        org.setOrganizationName("Org4");
        org.setNormalizedOrganizationName("org4");
        org.setRegistryNumber("REG4");
        org.setContactEmail("org4@example.com");
        org.setCompanySize(40);
        org.setYearFounded(2014);
        OrganizationDTO saved = organizationService.createOrganization(org);

        organizationService.deleteOrganization(saved.getId());

        Optional<Organization> fromDb = organizationRepository.findById(saved.getId());
        assertThat(fromDb).isEmpty();
    }
}
