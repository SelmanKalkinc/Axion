package com.axion.user.service;

import com.axion.common.dto.OrganizationDTO;
import com.axion.user.integration.OrganizationClient;
import com.axion.user.model.User;
import com.axion.common.enums.UserRole;
import com.axion.user.model.UserStatus;
import com.axion.user.repository.UserRepository;
import com.axion.user.util.RequestUserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository repository;
    private final RequestUserProvider requestUserProvider;
    private final OrganizationClient organizationClient;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository repository, RequestUserProvider requestUserProvider, OrganizationClient organizationClient, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.requestUserProvider = requestUserProvider;
        this.organizationClient = organizationClient;
        this.passwordEncoder = passwordEncoder;
    }

    // USER CRUD

    public List<User> getAllUsers() {
        return repository.findAll();
    }

    public User getUser(UUID id) {
        return repository.findById(id).orElseThrow();
    }

    public User createUser(User user) {
        UUID currentUserId = requestUserProvider.getCurrentUserId();
        UserRole currentRole = requestUserProvider.getCurrentUserRole();
        System.out.println(currentRole);
        validateUserFields(user);

        if (currentRole == UserRole.MANAGER) {
            user.setUserRole(UserRole.USER);
            user.setStatus(UserStatus.PENDING);
        }
        if (currentRole == UserRole.ADMIN && user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedBy(currentUserId);
        user.setUpdatedBy(currentUserId);
        user.setNormalizedName(normalizeName(user.getFullName()));

        return repository.save(user);
    }

    public User updateUser(UUID id, User updatedUser) {
        UserRole currentRole = requestUserProvider.getCurrentUserRole();
        UUID currentUserId = requestUserProvider.getCurrentUserId();

        User existingUser = repository.findById(id).orElseThrow();

        // USER sadece kendi kaydını güncelleyebilir
        if (currentRole == UserRole.USER && !existingUser.getId().equals(currentUserId)) {
            throw new SecurityException("USER can only update their own record.");
        }

        // ROL bazlı status güncelleme
        if (currentRole == UserRole.MANAGER) {
            // MANAGER sadece USER rolündeki kullanıcıların statusunu güncelleyebilir
            if (existingUser.getUserRole() != UserRole.USER) {
                throw new SecurityException("MANAGER can only update USER status.");
            }
            existingUser.setStatus(updatedUser.getStatus());
        } else if (currentRole == UserRole.ADMIN) {
            // ADMIN her kaydın status ve rolünü güncelleyebilir
            existingUser.setStatus(updatedUser.getStatus());
            existingUser.setUserRole(updatedUser.getUserRole());
        }

        // FullName ve email güncellemesi
        validateUserFields(updatedUser);

        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setNormalizedName(normalizeName(updatedUser.getFullName()));
        existingUser.setUpdatedBy(currentUserId);
        existingUser.setUpdatedAt(LocalDateTime.now());

        return repository.save(existingUser);
    }

    public void deleteUser(UUID id) {
        UserRole currentRole = requestUserProvider.getCurrentUserRole();

        if (currentRole != UserRole.ADMIN) {
            throw new SecurityException("Only ADMIN can delete users.");
        }

        repository.deleteById(id);
    }

    // ORGANIZATION RELATIONS

    public List<OrganizationDTO> getUserOrganizations(UUID userId) {
        List<UUID> orgIds = Optional.ofNullable(getUser(userId).getOrganizationIds())
                .orElse(Collections.emptyList());
        if (orgIds.isEmpty()) {
            return Collections.emptyList(); // Kullanıcının organizasyonu yoksa istek atma
        }
        return organizationClient.getOrganizationsByIds(orgIds);
    }


    // SEARCH

    public List<User> searchByNormalizedName(String normalizedName) {
        return repository.findByNormalizedNameContainingIgnoreCase(normalizedName);
    }

    public User searchByEmail(String email) {
        return repository.findByEmail(email).orElse(null);
    }

    // PRIVATE UTILITIES

    private void validateUserFields(User user) {
        if (!isValidFullName(user.getFullName())) {
            throw new IllegalArgumentException("Full name must contain only letters and spaces.");
        }

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }

        if (repository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email must be unique.");
        }
    }

    private String normalizeName(String name) {
        if (name == null) return null;
        return name.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private boolean isValidFullName(String name) {
        return name != null && name.matches("^[A-Za-z ]+$");
    }
}
