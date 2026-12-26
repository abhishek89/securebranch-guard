package com.bank.security.dto;

import com.bank.security.model.AuthenticationEvent;

import java.time.OffsetDateTime;

public record AuthenticationEventResponse(String eventId, String customerId, String branchId, String outcome,
                                          String reason, boolean duressDetected, OffsetDateTime occurredAt) {
    public static AuthenticationEventResponse from(AuthenticationEvent e) {
        return new AuthenticationEventResponse(e.getEventId(), e.getCustomerId(), e.getBranchId(), e.getOutcome(), e.getReason(), e.isDuressDetected(), e.getOccurredAt());
    }
}
