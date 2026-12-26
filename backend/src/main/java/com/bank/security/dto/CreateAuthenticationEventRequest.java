package com.bank.security.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CreateAuthenticationEventRequest(
 @NotBlank @Size(max=80) String eventId,
 @NotBlank @Size(max=80) String customerId,
 @NotBlank @Size(max=80) String branchId,
 @NotBlank @Pattern(regexp="(?i)SUCCESS|FAILED|DENIED|DURESS") String outcome,
 @Size(max=500) String reason,
 @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal livenessScore,
 @DecimalMin("0.0") BigDecimal matchDistance,
 boolean duressDetected) {}
