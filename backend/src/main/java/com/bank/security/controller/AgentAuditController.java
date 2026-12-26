package com.bank.security.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent/audit")
public class AgentAuditController {
    private final JdbcTemplate jdbc;
    public AgentAuditController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(name = "limit", defaultValue = "100") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return jdbc.queryForList("""
            SELECT id, event_id AS \"eventId\", tool_name AS \"toolName\", detail,
                   created_at AS \"createdAt\"
            FROM agent_audit_log ORDER BY created_at DESC LIMIT ?
            """, safeLimit);
    }
}
