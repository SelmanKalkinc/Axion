package com.axion.user.model;

import com.axion.common.enums.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Full name must contain only letters and spaces")
    @Column(nullable = false)
    private String fullName;

    @NotBlank
    @Column(nullable = false)
    private String normalizedName;

    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    @ElementCollection
    private List<UUID> organizationIds;

    @Column(nullable = false)
    private String password;

    @Column
    private UUID createdBy;

    @Column
    private UUID updatedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
