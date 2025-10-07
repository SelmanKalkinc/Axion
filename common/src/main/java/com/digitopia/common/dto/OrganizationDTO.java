package com.axion.common.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
public class OrganizationDTO {
    private UUID id;
    private String organizationName;
    private String normalizedOrganizationName;
    private String registryNumber;
    private String contactEmail;
    private Integer companySize;
    private Integer yearFounded;
}

