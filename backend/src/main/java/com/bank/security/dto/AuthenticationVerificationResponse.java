package com.bank.security.dto;

public record AuthenticationVerificationResponse(
        String eventId,
        String customerId,
        String branchId,
        String authenticationDecision,
        boolean faceMatched,
        boolean authenticationGranted,
        Double matchDistance,
        Double matchThreshold,
        String model,
        String message,
        String nextStep) {}
