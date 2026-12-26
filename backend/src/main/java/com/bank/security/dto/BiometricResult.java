package com.bank.security.dto;

public record BiometricResult(
        String customerId,
        boolean verified,
        double distance,
        double threshold,
        String model,
        String message) {}
