package com.bank.security.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidents")
public class SecurityIncidentController {
    private final JdbcTemplate jdbc;
    public SecurityIncidentController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(name = "limit", defaultValue = "100") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return jdbc.queryForList("""
            SELECT incident_id AS \"incidentId\", event_id AS \"eventId\", customer_id AS \"customerId\",
                   branch_id AS \"branchId\", reason, status, created_at AS \"createdAt\"
            FROM security_incidents ORDER BY created_at DESC LIMIT ?
            """, safeLimit);
    }
}
