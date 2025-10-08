package com.axion.organization.initializer;

import com.axion.organization.model.Organization;
import com.axion.organization.repository.OrganizationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class DataInitializer {

    public static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");


    @Bean
    CommandLineRunner init(OrganizationRepository organizationRepository) {
        return args -> {

            // Organization 1
            if (organizationRepository.findByRegistryNumber("REG-001").isEmpty()) {
                Organization org1 = new Organization();
                org1.setOrganizationName("Axion Organization 1");
                org1.setNormalizedOrganizationName("axionorganization1");
                org1.setRegistryNumber("REG-001");
                org1.setContactEmail("contact1@axion.com");
                org1.setCompanySize(50);
                org1.setYearFounded(2015);
                org1.setCreatedBy(SYSTEM_USER_ID);
                org1.setUpdatedBy(SYSTEM_USER_ID);
                organizationRepository.save(org1);
            }

            // Organization 2
            if (organizationRepository.findByRegistryNumber("REG-002").isEmpty()) {
                Organization org2 = new Organization();
                org2.setOrganizationName("Axion Organization 2");
                org2.setNormalizedOrganizationName("axionorganization2");
                org2.setRegistryNumber("REG-002");
                org2.setContactEmail("contact2@axion.com");
                org2.setCompanySize(100);
                org2.setYearFounded(2018);
                org2.setCreatedBy(SYSTEM_USER_ID);
                org2.setUpdatedBy(SYSTEM_USER_ID);
                organizationRepository.save(org2);
            }

        };
    }
}
