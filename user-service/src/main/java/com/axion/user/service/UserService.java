package com.axion.user.service;

import com.axion.common.dto.OrganizationDTO;
import com.axion.common.dto.UserDTO;
import com.axion.user.exception.UserErrorCode;
import com.axion.user.exception.UserException;
import com.axion.user.integration.OrganizationClient;
import com.axion.user.model.RegisterRequest;
import com.axion.user.model.User;
import com.axion.common.enums.UserRole;
import com.axion.common.enums.UserStatus;
import com.axion.user.repository.UserRepository;
import com.axion.user.util.RequestUserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository repository;
    private final RequestUserProvider requestUserProvider;
    private final OrganizationClient organizationClient;
    private final PasswordEncoder passwordEncoder;
    public static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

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

    public Optional<User> getUser(UUID id) {
        return repository.findById(id);
    }

    public User createUser(User user) {
        UUID currentUserId = requestUserProvider.getCurrentUserId();
        UserRole currentRole = requestUserProvider.getCurrentUserRole();
        System.out.println(currentRole);
        validateUserFieldsForCreate(user);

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

        // USER can only update their own record
        if (currentRole == UserRole.USER && !existingUser.getId().equals(currentUserId)) {
            throw new UserException(UserErrorCode.UNAUTHORIZED_UPDATE);
        }

        // Status update rules
        if (currentRole == UserRole.MANAGER) {
            // MANAGER can only update USER status
            if (existingUser.getUserRole() != UserRole.USER) {
                throw new UserException(UserErrorCode.UNAUTHORIZED_MANAGER_UPDATE);
            }
            existingUser.setStatus(updatedUser.getStatus());
        } else if (currentRole == UserRole.ADMIN) {
            // ADMIN can update status and role of any user
            existingUser.setStatus(updatedUser.getStatus());
            existingUser.setUserRole(updatedUser.getUserRole());
        }

        // FullName and email update
        validateUserFieldsForUpdate(updatedUser, existingUser.getId());

        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setNormalizedName(normalizeName(updatedUser.getFullName()));
        existingUser.setUpdatedBy(currentUserId);
        existingUser.setUpdatedAt(LocalDateTime.now());
        if (updatedUser.getPassword() != null) {
            existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }
        return repository.save(existingUser);
    }

    public void deleteUser(UUID id) {
        UserRole currentRole = requestUserProvider.getCurrentUserRole();

        if (currentRole != UserRole.ADMIN) {
            throw new UserException(UserErrorCode.ONLY_ADMIN_CAN_DELETE);
        }

        User user = repository.findById(id)
                .orElseThrow(() -> new UserException(UserErrorCode.USER_NOT_FOUND));

        repository.delete(user);
    }

    public void addOrganizationToUser(UUID userId, UUID organizationId) {
        User user = repository.findById(userId).orElseThrow();
        List<UUID> orgIds = user.getOrganizationIds();

        if (orgIds == null) {
            orgIds = new ArrayList<>();
        }

        if (!orgIds.contains(organizationId)) {
            orgIds.add(organizationId);
            user.setOrganizationIds(orgIds);
            user.setUpdatedAt(LocalDateTime.now());
            user.setUpdatedBy(SYSTEM_USER_ID); // SYSTEM user
            repository.save(user);
        }
    }

    // ORGANIZATION RELATIONS

    public List<OrganizationDTO> getUserOrganizations(UUID userId) {
        Optional<User> userOpt = getUser(userId);
        List<UUID> orgIds = userOpt
                .map(User::getOrganizationIds)
                .orElse(Collections.emptyList());

        if (orgIds.isEmpty()) {
            return Collections.emptyList();
        }
        return organizationClient.getOrganizationsByIds(orgIds);

    }

    public List<UserDTO> getUsersByOrganization(UUID organizationId) {
        List<User> users = repository.findAllByOrganizationId(organizationId);
        return users.stream().map(this::toDTO).collect(Collectors.toList());
    }

    // AUTH AND REGISTRATION

    // User password check
    public boolean checkPassword(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    // Register user
    public User registerUser(RegisterRequest request) {
        if (repository.existsByEmail(request.getEmail())) {
            throw new UserException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setNormalizedName(normalizeName(request.getFullName()));
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setUserRole(UserRole.USER); // default role
        user.setStatus(UserStatus.PENDING);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return repository.save(user);
    }

    // SEARCH

    public Page<User> searchByNormalizedName(String normalizedName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        String normalized = normalizedName.toLowerCase().replaceAll("[^a-z0-9]", "");
        return repository.findByNormalizedNameContainingIgnoreCase(normalized, pageable);
    }

    public User searchByEmail(String email) {
        return repository.findByEmail(email).orElse(null);
    }

    // PRIVATE UTILITIES

    // CREATE validation
    private void validateUserFieldsForCreate(User user) {
        if (!isValidFullName(user.getFullName())) {
            throw new UserException(UserErrorCode.INVALID_FULL_NAME);
        }

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new UserException(UserErrorCode.INVALID_EMAIL);
        }

        if (repository.existsByEmail(user.getEmail())) {
            throw new UserException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new UserException(UserErrorCode.PASSWORD_EMPTY);
        }
    }

    // UPDATE validation
    private void validateUserFieldsForUpdate(User user, UUID existingUserId) {
        if (!isValidFullName(user.getFullName())) {
            throw new UserException(UserErrorCode.INVALID_FULL_NAME);
        }

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new UserException(UserErrorCode.INVALID_EMAIL);
        }

        if (repository.existsByEmailAndIdNot(user.getEmail(), existingUserId)) {
            throw new UserException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }

    }


    private String normalizeName(String name) {
        if (name == null) return null;
        return name.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private boolean isValidFullName(String name) {
        return name != null && name.matches("^[A-Za-z ]+$");
    }

    private UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setStatus(user.getStatus());
        dto.setUserRole(user.getUserRole());
        dto.setOrganizationIds(user.getOrganizationIds());
        return dto;
    }
}
