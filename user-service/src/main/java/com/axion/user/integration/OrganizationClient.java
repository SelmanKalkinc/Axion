package com.axion.user.integration;

import com.axion.common.dto.OrganizationDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class OrganizationClient {

    private final RestTemplate restTemplate;
    private final String organizationServiceUrl;

    public OrganizationClient(RestTemplate restTemplate,
                                  @Value("${services.organization.url}") String organizationServiceUrl) {
        this.restTemplate = restTemplate;
        this.organizationServiceUrl = organizationServiceUrl;
    }

    public List<OrganizationDTO> getOrganizationsByIds(List<UUID> ids) {
        String url = organizationServiceUrl + "/organizations/batch";
        OrganizationDTO[] response = restTemplate.postForObject(url, ids, OrganizationDTO[].class);
        return Arrays.asList(response);
    }

}
