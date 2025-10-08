package com.axion.organization.service;

import com.axion.common.dto.OrganizationDTO;
import com.axion.common.dto.UserDTO;
import com.axion.common.enums.UserRole;
import com.axion.organization.integration.UserClient;
import com.axion.organization.model.Organization;
import com.axion.organization.repository.OrganizationRepository;
import com.axion.organization.util.RequestUserProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private final OrganizationRepository repository;
    private final RequestUserProvider requestUserProvider;
    private final UserClient userClient;

    public OrganizationService(OrganizationRepository repository, RequestUserProvider requestUserProvider,
                               UserClient userClient) {
        this.repository = repository;
        this.requestUserProvider = requestUserProvider;
        this.userClient = userClient;
    }

    // CREATE
    public OrganizationDTO createOrganization(OrganizationDTO dto) {
        if (requestUserProvider.getCurrentUserRole() != UserRole.ADMIN) {
            throw new SecurityException("Only ADMIN can create organizations.");
        }

        if (repository.findByRegistryNumber(dto.getRegistryNumber()).isPresent()) {
            throw new IllegalArgumentException("Registry number already exists.");
        }

        Organization entity = fromDTO(dto);
        Organization saved = repository.save(entity);
        return toDTO(saved);
    }

    // GET ALL
    public List<OrganizationDTO> getAllOrganizations() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<OrganizationDTO> getByRegistryNumber(String registryNumber) {
        return repository.findByRegistryNumber(registryNumber)
                .map(this::toDTO);
    }

    public List<OrganizationDTO> searchByNormalizedName(String name) {
        return repository.findByNormalizedOrganizationNameContainingIgnoreCase(name).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void deleteOrganization(UUID id) {
        if (requestUserProvider.getCurrentUserRole() != UserRole.ADMIN) {
            throw new SecurityException("Only ADMIN can delete organizations.");
        }
        repository.deleteById(id);
    }

    public List<OrganizationDTO> getOrganizationsByIds(List<UUID> ids) {
        return repository.findAllById(ids).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // SEARCH

    // Search by normalized name, year, company size
    public List<OrganizationDTO> searchOrganizations(String name, Integer year, Integer size) {
        String normalized = name != null ? name.toLowerCase() : null;
        List<Organization> results = repository.searchOrganizations(normalized, year, size);
        return results.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // GET all users for an organization
    public List<UserDTO> getUsersByOrganization(UUID orgId) {
        repository.findById(orgId).orElseThrow(() -> new IllegalArgumentException("Organization not found"));
        return userClient.getUsersByOrganization(orgId);
    }

    // PRIVATE UTILITIES

    private OrganizationDTO toDTO(Organization org) {
        OrganizationDTO dto = new OrganizationDTO();
        dto.setId(org.getId());
        dto.setOrganizationName(org.getOrganizationName());
        dto.setNormalizedOrganizationName(org.getNormalizedOrganizationName());
        dto.setRegistryNumber(org.getRegistryNumber());
        dto.setContactEmail(org.getContactEmail());
        dto.setCompanySize(org.getCompanySize());
        dto.setYearFounded(org.getYearFounded());
        return dto;
    }

    private Organization fromDTO(OrganizationDTO dto) {
        Organization org = new Organization();
        org.setOrganizationName(dto.getOrganizationName());
        org.setNormalizedOrganizationName(normalizeName(dto.getOrganizationName()));
        org.setRegistryNumber(dto.getRegistryNumber());
        org.setContactEmail(dto.getContactEmail());
        org.setCompanySize(dto.getCompanySize());
        org.setYearFounded(dto.getYearFounded());
        return org;
    }

    private String normalizeName(String name) {
        if (name == null) return null;
        return name.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}
