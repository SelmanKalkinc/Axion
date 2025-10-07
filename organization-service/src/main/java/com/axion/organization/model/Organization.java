package com.axion.organization.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = "registryNumber")
})
public class Organization {

    @Id
    @GeneratedValue
    private UUID id;

    private String organizationName;
    private String normalizedOrganizationName;
    private String registryNumber;
    private String contactEmail;
    private Integer companySize;
    private Integer yearFounded;

    private UUID createdBy;
    private UUID updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
