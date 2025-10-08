package com.axion.organization.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        //Pass the token to other services on all requests
        restTemplate.getInterceptors().add((request, body, execution) -> {
            var attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                var servletRequest = attributes.getRequest();
                String token = servletRequest.getHeader("Authorization");
                if (token != null) {
                    request.getHeaders().add("Authorization", token);
                }
            }
            return execution.execute(request, body);
        });

        return restTemplate;
    }
}

