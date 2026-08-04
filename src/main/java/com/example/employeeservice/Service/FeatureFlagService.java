package com.example.employeeservice.Service;


import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class FeatureFlagService {

    private static final String APPCONFIG_URL =
            "http://localhost:2772/applications/employee-service/environments/dev/configurations/employee-feature-flags";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean isEmployeeDashboardEnabled() {

        try {
            String response =
                    restTemplate.getForObject(APPCONFIG_URL, String.class);

            JsonNode root = objectMapper.readTree(response);

            return root
                    .path("employee_dashboard")
                    .path("enabled")
                    .asBoolean(false);

        } catch (Exception e) {
            System.out.println(
                    "Unable to retrieve employee_dashboard feature flag: "
                    + e.getMessage()
            );

            return false;
        }
    }
}