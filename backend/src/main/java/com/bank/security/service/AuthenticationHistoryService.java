package com.bank.security.service;

import com.bank.security.model.AuthenticationEvent;
import com.bank.security.repository.AuthenticationEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticationHistoryService {
    private final AuthenticationEventRepository repo;

    public AuthenticationHistoryService(AuthenticationEventRepository repo) {
        this.repo = repo;
    }

    public AuthenticationEvent requireEvent(String id) {
        return repo.findByEventId(id).orElseThrow(() -> new IllegalArgumentException("Unknown eventId: " + id));
    }

    public String historyText(String id) {
        var e = requireEvent(id);
        List<AuthenticationEvent> rows = repo.findTop10ByCustomerIdOrderByOccurredAtDesc(e.getCustomerId());
        return rows.stream().map(x -> "eventId=" + x.getEventId() + ", outcome=" + x.getOutcome() + ", branch=" + x.getBranchId() + ", duress=" + x.isDuressDetected() + ", at=" + x.getOccurredAt() + ", reason=" + x.getReason()).toList().toString();
    }
}
