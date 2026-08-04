package com.example.employeeservice.controller;

// import com.example.employeeservice.Service..FeatureFlagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.employeeservice.Service.FeatureFlagService;

@RestController
public class FeatureController {

    private final FeatureFlagService featureFlagService;

    public FeatureController(FeatureFlagService featureFlagService) {
        this.featureFlagService = featureFlagService;
    }

    @GetMapping("/feature/dashboard")
    public ResponseEntity<String> dashboard() {

        if (featureFlagService.isEmployeeDashboardEnabled()) {

            return ResponseEntity.ok(
                    "Employee Dashboard Feature is ENABLED"
            );
        }

        return ResponseEntity
                .status(403)
                .body("Employee Dashboard Feature is DISABLED");
    }
}