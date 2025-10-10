package com.axion.user.controller;

import com.axion.common.dto.OrganizationDTO;
import com.axion.common.dto.UserDTO;
import com.axion.user.exception.UserErrorCode;
import com.axion.user.exception.UserException;
import com.axion.user.model.User;
import com.axion.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable UUID id) {
        User user = service.getUser(id)
                .orElseThrow(() -> new UserException(UserErrorCode.USER_NOT_FOUND));
        return ResponseEntity.ok(user);
    }

    @PostMapping
    public User createUser(@Valid @RequestBody User user) {
        return service.createUser(user);
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable UUID id, @Valid @RequestBody User user) {
        return service.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        if (!service.getUser(id).isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        service.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/organizations")
    public List<OrganizationDTO> getUserOrganizations(@PathVariable UUID id) {
        return service.getUserOrganizations(id);
    }

    //Search by normalized name (paged)
    @GetMapping("/search/name")
    public Page<User> searchByNormalizedName(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.searchByNormalizedName(query, page, size);
    }

    //Search by email (single user)
    @GetMapping("/search/email")
    public User searchByEmail(@RequestParam String email) {
        return service.searchByEmail(email);
    }

    @GetMapping("/organization/{organizationId}")
    public List<UserDTO> getUsersByOrganization(@PathVariable UUID organizationId) {
        return service.getUsersByOrganization(organizationId);
    }
}
