package com.axion.user.repository;

import com.axion.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Page<User> findByNormalizedNameContainingIgnoreCase(String normalizedName, Pageable pageable);

    boolean existsByEmail(String email); // Check if email exists

    @Query("SELECT u FROM User u JOIN u.organizationIds orgId WHERE orgId = :organizationId")
    List<User> findAllByOrganizationId(@Param("organizationId") UUID organizationId);

    // Email uniqueness check excluding a specific user ID
    boolean existsByEmailAndIdNot(String email, UUID id);
}
