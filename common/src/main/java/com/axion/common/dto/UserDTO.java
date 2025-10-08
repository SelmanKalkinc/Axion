package com.axion.common.dto;

import com.axion.common.enums.UserRole;
import com.axion.common.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class UserDTO {

    private UUID id;
    private String email;
    private UserStatus status;
    private String fullName;
    private String normalizedName;
    private UserRole userRole;
    private List<UUID> organizationIds;
    private UUID createdBy;
    private UUID updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}