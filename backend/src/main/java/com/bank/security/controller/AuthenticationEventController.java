package com.bank.security.controller;

import com.bank.security.dto.AuthenticationEventResponse;
import com.bank.security.dto.CreateAuthenticationEventRequest;
import com.bank.security.model.AuthenticationEvent;
import com.bank.security.repository.AuthenticationEventRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class AuthenticationEventController {
 private final AuthenticationEventRepository repo;
 private final JdbcTemplate jdbc;

 public AuthenticationEventController(AuthenticationEventRepository repo, JdbcTemplate jdbc) {
  this.repo = repo;
  this.jdbc = jdbc;
 }

 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public AuthenticationEventResponse create(@Valid @RequestBody CreateAuthenticationEventRequest r) {
  if (repo.findByEventId(r.eventId()).isPresent()) throw new IllegalArgumentException("eventId already exists: " + r.eventId());
  boolean duress = r.duressDetected() || r.outcome().equalsIgnoreCase("DURESS");
  return AuthenticationEventResponse.from(repo.save(new AuthenticationEvent(r.eventId(), r.customerId(), r.branchId(), r.outcome().toUpperCase(), r.reason(), r.livenessScore(), r.matchDistance(), duress)));
 }

 @GetMapping
 public List<Map<String, Object>> list(@RequestParam(name = "limit", defaultValue = "100") int limit) {
  int safeLimit = Math.max(1, Math.min(limit, 500));
  return jdbc.queryForList("""
            SELECT event_id AS \"eventId\", customer_id AS \"customerId\", branch_id AS \"branchId\",
                   outcome, reason, duress_detected AS \"duressDetected\", match_distance AS \"matchDistance\",
                   occurred_at AS \"occurredAt\"
            FROM authentication_events ORDER BY occurred_at DESC LIMIT ?
            """, safeLimit);
 }

 @GetMapping("/{eventId}")
 public AuthenticationEventResponse get(@PathVariable("eventId") String eventId) {
  return AuthenticationEventResponse.from(repo.findByEventId(eventId).orElseThrow(() -> new IllegalArgumentException("Unknown eventId: " + eventId)));
 }
}
