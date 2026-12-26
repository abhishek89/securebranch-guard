package com.bank.security.controller;

import com.bank.security.biometric.BiometricWorkflowService;
import com.bank.security.dto.AuthenticationVerificationResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/authentication")
public class BiometricAuthenticationController {
    private final BiometricWorkflowService workflow;

    public BiometricAuthenticationController(BiometricWorkflowService workflow) { this.workflow = workflow; }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map> register(@RequestParam("customerId") String customerId,
                                            @RequestParam("image") MultipartFile image) throws IOException {
        return ResponseEntity.ok(workflow.register(customerId, image));
    }

    @PostMapping(value = "/verify", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AuthenticationVerificationResponse verify(@RequestParam("customerId") String customerId,
                                                       @RequestParam(value = "branchId", defaultValue = "BR-001") String branchId,
                                                       @RequestParam(value = "duressDetected", defaultValue = "false") boolean duressDetected,
                                                       @RequestParam("image") MultipartFile image) throws IOException {
        return workflow.verify(customerId, branchId, duressDetected, image);
    }
}
