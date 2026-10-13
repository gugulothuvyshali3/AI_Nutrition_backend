package com.nutrismart.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@CrossOrigin(originPatterns = "*")
public class HealthController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "app", "NutriSmart AI Backend API",
                "version", "1.0.0",
                "message", "Backend is live and running successfully!",
                "endpoints", Map.of(
                        "health", "/api/health",
                        "foods", "/api/foods",
                        "students", "/api/students",
                        "dashboard", "/api/dashboard/stats"
                )
        ));
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "app", "NutriSmartAI",
                "version", "1.0.0",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
