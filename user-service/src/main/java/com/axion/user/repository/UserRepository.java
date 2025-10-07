package com.axion.user.repository;

import com.axion.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    List<User> findByNormalizedNameContainingIgnoreCase(String normalizedName);
    Optional<User> findByNormalizedName(String normalizedName); // Tam eşleşme için
    boolean existsByEmail(String email); // Email benzersizliği için
}
