package com.axion.organization.integration;

import com.axion.common.dto.UserDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class UserClient {

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserClient(RestTemplate restTemplate,
                      @Value("${services.user.url}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    public List<UserDTO> getUsersByOrganization(UUID organizationId) {
        String url = userServiceUrl + "/users/organization/" + organizationId;
        UserDTO[] response = restTemplate.getForObject(url, UserDTO[].class);
        return Arrays.asList(response);
    }
}
