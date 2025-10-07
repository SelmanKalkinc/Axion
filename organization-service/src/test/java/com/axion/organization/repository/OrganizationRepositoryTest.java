package com.axion.organization.repository;

import com.axion.organization.model.Organization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class OrganizationRepositoryTest {

    @Autowired
    private OrganizationRepository organizationRepository;

    private Organization savedOrg;

    @BeforeEach
    void setup() {
        organizationRepository.deleteAll();

        Organization org = new Organization();
        org.setOrganizationName("axion");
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
        assertThat(found.get().getOrganizationName()).isEqualTo("axion");
    }

    @Test
    void testFindByNormalizedOrganizationName() {
        Optional<Organization> found = organizationRepository.findByNormalizedOrganizationName("axion");
        assertThat(found).isPresent();
        assertThat(found.get().getRegistryNumber()).isEqualTo("REG-001");
    }

    @Test
    void testSaveAndFindAll() {
        var all = organizationRepository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getOrganizationName()).isEqualTo("axion");
    }

    @Test
    void testDeleteOrganization() {
        organizationRepository.delete(savedOrg);
        assertThat(organizationRepository.findAll()).isEmpty();
    }
}
