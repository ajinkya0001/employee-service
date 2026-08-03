package com.example.employeeservice.controller;

import com.example.employeeservice.model.Employee;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    @GetMapping("/employees")
    public List<Employee> getEmployees() {
        return List.of(
                new Employee(1L, "Ajinkya 🚀 CI/CD Build #2 new VErsion", "Senior DevOps"),
                new Employee(2L, "GitHub Webhook Triggered", "Jenkins"),
                new Employee(3L, "Rolling Deployment Successful", "Amazon ECS"),
                new Employee(4L, "Feature/Login branch testing", "Devops Testing"),
                new Employee(5L, "Testing a ECR older images deletion", "ECR Testing")
        );
    }

    @GetMapping("/version")
    public String version() {
        return "Employee Service Version 6 Of the Application | Deployed at: " + LocalDateTime.now();
<<<<<<< HEAD

=======
>>>>>>> 3a5fb5a (Rolling Deployment : version 6)
    }
    @GetMapping("/deployment")
    public String deployment() {
        return """
            Deployment Details

            Application : Employee Service
            Version     : v2
            Environment : Production
            Platform    : AWS ECS Fargate
            CI/CD       : Jenkins + GitHub Webhook
            Status      : Running Successfully
            """;
    }
    @GetMapping("/devops")
    public String devops() {
        return """
        ██████╗ ███████╗██╗   ██╗ ██████╗ ██████╗ ███████╗
        ██╔══██╗██╔════╝██║   ██║██╔═══██╗██╔══██╗██╔════╝
        ██║  ██║█████╗  ██║   ██║██║   ██║██████╔╝███████╗
        ██║  ██║██╔══╝  ╚██╗ ██╔╝██║   ██║██╔═══╝ ╚════██║
        ██████╔╝███████╗ ╚████╔╝ ╚██████╔╝██║     ███████║
        ╚═════╝ ╚══════╝  ╚═══╝   ╚═════╝ ╚═╝     ╚══════╝

        CI/CD Pipeline Completed Successfully 🚀
        """;
    }
}