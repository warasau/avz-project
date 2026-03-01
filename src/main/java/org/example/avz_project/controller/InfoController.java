package org.example.avz_project.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
public class InfoController {

    @GetMapping("/")
    public Map<String, Object> projectInfo() {
        return Map.of(
                "project", "Server-Side API (Spring Boot)",
                "status", "UP",
                "version", "1.0.0",
                "timestamp", LocalDateTime.now()
        );
    }
}