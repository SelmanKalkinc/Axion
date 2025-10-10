package com.axion.organization.repository;

import com.axion.organization.model.Organization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// Mostly AI generated

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.yml")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ImportAutoConfiguration(exclude = FlywayAutoConfiguration.class)
public class OrganizationRepositoryTest {

    @Autowired
    private OrganizationRepository organizationRepository;

    private Organization savedOrg;

    @BeforeEach
    void setup() {
        // Clear database
        organizationRepository.deleteAll();

        // Create test organization
        Organization org = new Organization();
        org.setOrganizationName("Axion Ltd");
        org.setNormalizedOrganizationName("axion");
        org.setRegistryNumber("REG-001");
        org.setContactEmail("info@axion.com");
        org.setCompanySize(50);
        org.setYearFounded(2015);

        savedOrg = organizationRepository.save(org);
    }

    @Test
    void testFindByRegistryNumber() {
        Optional<Organization> found = organizationRepository.findByRegistryNumber("REG-001");
        assertThat(found).isPresent();
        assertThat(found.get().getOrganizationName()).isEqualTo("Axion Ltd");
    }

    @Test
    void testFindByNormalizedOrganizationName() {
        Optional<Organization> found = organizationRepository.findByNormalizedOrganizationName("axion");
        assertThat(found).isPresent();
        assertThat(found.get().getRegistryNumber()).isEqualTo("REG-001");
    }

    @Test
    void testFindByNormalizedOrganizationNameContainingIgnoreCase() {
        List<Organization> results = organizationRepository.findByNormalizedOrganizationNameContainingIgnoreCase("AX");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getOrganizationName()).isEqualTo("Axion Ltd");
    }

    @Test
    void testSearchOrganizationsByName() {
        List<Organization> results = organizationRepository.searchOrganizations("axion", null, null);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getRegistryNumber()).isEqualTo("REG-001");
    }

    @Test
    void testSearchOrganizationsByYear() {
        List<Organization> results = organizationRepository.searchOrganizations(null, 2015, null);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getOrganizationName()).isEqualTo("Axion Ltd");
    }

    @Test
    void testSearchOrganizationsBySize() {
        List<Organization> results = organizationRepository.searchOrganizations(null, null, 50);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getOrganizationName()).isEqualTo("Axion Ltd");
    }

    @Test
    void testSaveAndFindAll() {
        List<Organization> all = organizationRepository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getOrganizationName()).isEqualTo("Axion Ltd");
    }

    @Test
    void testDeleteOrganization() {
        organizationRepository.delete(savedOrg);
        assertThat(organizationRepository.findAll()).isEmpty();
    }

    @Test
    void testDeleteById() {
        organizationRepository.deleteById(savedOrg.getId());
        assertThat(organizationRepository.findById(savedOrg.getId())).isEmpty();
    }
}
