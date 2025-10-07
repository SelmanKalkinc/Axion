package com.axion.organization.repository;

import com.axion.organization.model.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByRegistryNumber(String registryNumber);

    List<Organization> findByNormalizedOrganizationNameContainingIgnoreCase(String normalizedOrganizationName);

    Optional<Organization> findByNormalizedOrganizationName(String normalizedOrganizationName);

    List<Organization> findByYearFounded(Integer yearFounded);

    List<Organization> findByCompanySize(Integer companySize);
}
