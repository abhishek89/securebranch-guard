package com.bank.security.biometric;

import com.bank.security.dto.AuthenticationVerificationResponse;
import com.bank.security.dto.BiometricResult;
import com.bank.security.model.AuthenticationEvent;
import com.bank.security.repository.AuthenticationEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.Map;

@Service
public class BiometricWorkflowService {
    private final BiometricClient biometricClient;
    private final AuthenticationEventRepository events;

    public BiometricWorkflowService(BiometricClient biometricClient, AuthenticationEventRepository events) {
        this.biometricClient = biometricClient;
        this.events = events;
    }

    public Map register(String customerId, MultipartFile image) throws IOException {
        if (customerId == null || !customerId.matches("[A-Za-z0-9_-]{1,50}")) {
            throw new IllegalArgumentException("Invalid customerId");
        }
        if (image == null || image.isEmpty()) throw new IllegalArgumentException("Image is required");
        return biometricClient.register(customerId, image);
    }

    @Transactional
    public AuthenticationVerificationResponse verify(String customerId, String branchId,
                                                       boolean duressDetected, MultipartFile image) throws IOException {
        if (customerId == null || !customerId.matches("[A-Za-z0-9_-]{1,50}")) throw new IllegalArgumentException("Invalid customerId");
        if (branchId == null || !branchId.matches("[A-Za-z0-9_-]{1,50}")) throw new IllegalArgumentException("Invalid branchId");
        if (image == null || image.isEmpty()) throw new IllegalArgumentException("Image is required");

        BiometricResult result = biometricClient.verify(customerId, image);
        String decision = duressDetected ? "DURESS" : result.verified() ? "SUCCESS" : "FAILED";
        boolean granted = result.verified() && !duressDetected;
        String reason = duressDetected ? "Duress signal supplied to deterministic demo workflow" : result.message();
        String eventId = "BIO-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();

        events.save(new AuthenticationEvent(eventId, customerId, branchId, decision, reason,
                null, BigDecimal.valueOf(result.distance()), duressDetected));

        String next = "SUCCESS".equals(decision)
                ? "Authentication succeeded; no agent investigation required."
                : "Event recorded. Call POST /api/agent/investigate/" + eventId + " to run the security investigation.";

        return new AuthenticationVerificationResponse(eventId, customerId, branchId, decision,
                result.verified(), granted, result.distance(), result.threshold(), result.model(), reason, next);
    }
}
