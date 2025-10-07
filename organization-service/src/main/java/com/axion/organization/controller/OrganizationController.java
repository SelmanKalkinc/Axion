package com.axion.organization.controller;

import com.axion.common.dto.OrganizationDTO;
import com.axion.organization.service.OrganizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/organizations")
public class OrganizationController {

    private final OrganizationService service;

    public OrganizationController(OrganizationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationDTO create(@RequestBody OrganizationDTO org) {
        return service.createOrganization(org);
    }

    @GetMapping
    public ResponseEntity<List<OrganizationDTO>> getAll() {
        return ResponseEntity.ok(service.getAllOrganizations());
    }

    @GetMapping("/registry/{registryNumber}")
    public ResponseEntity<OrganizationDTO> getByRegistryNumber(@PathVariable String registryNumber) {
        return service.getByRegistryNumber(registryNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<OrganizationDTO>> searchByNormalizedName(@RequestParam String name) {
        return ResponseEntity.ok(service.searchByNormalizedName(name));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch")
    public ResponseEntity<List<OrganizationDTO>> getOrganizationsByIds(@RequestBody List<UUID> ids) {
        return ResponseEntity.ok(service.getOrganizationsByIds(ids));
    }

}
