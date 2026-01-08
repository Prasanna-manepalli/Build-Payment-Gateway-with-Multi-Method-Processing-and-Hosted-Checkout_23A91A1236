package com.gateway.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();

        String databaseStatus = "disconnected";
        try {
            jdbcTemplate.execute("SELECT 1");
            databaseStatus = "connected";
        } catch (Exception e) {
            databaseStatus = "disconnected";
        }

        response.put("status", "healthy");
        response.put("database", databaseStatus);
        response.put("timestamp", DateTimeFormatter.ISO_INSTANT.format(Instant.now()));

        return response;
    }
}
