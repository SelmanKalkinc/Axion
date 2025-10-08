package com.axion.user.model;

import com.axion.common.enums.UserRole;
import com.axion.common.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @NotBlank
    @Column(nullable = false)
    private String fullName;

    @NotBlank
    @Column(nullable = false)
    private String normalizedName;

    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    @ElementCollection(fetch = FetchType.EAGER)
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
