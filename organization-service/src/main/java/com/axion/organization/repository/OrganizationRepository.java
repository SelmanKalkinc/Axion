package com.axion.organization.repository;

import com.axion.organization.model.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByRegistryNumber(String registryNumber);

    List<Organization> findByNormalizedOrganizationNameContainingIgnoreCase(String normalizedOrganizationName);

    Optional<Organization> findByNormalizedOrganizationName(String normalizedOrganizationName);

    // AI Generated

    @Query("SELECT o FROM Organization o WHERE " +
            "(:name IS NULL OR LOWER(o.normalizedOrganizationName) LIKE %:name%) AND " +
            "(:year IS NULL OR o.yearFounded = :year) AND " +
            "(:size IS NULL OR o.companySize = :size)")
    List<Organization> searchOrganizations(
            @Param("name") String name,
            @Param("year") Integer year,
            @Param("size") Integer size
    );
}
