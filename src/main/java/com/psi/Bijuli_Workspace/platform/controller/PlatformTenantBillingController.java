package com.psi.Bijuli_Workspace.platform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantBillingAlertRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantChargeRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantPaymentRequest;
import com.psi.Bijuli_Workspace.platform.service.PlatformTenantBillingService;

@RestController
@RequestMapping("/api/platform/tenants/{identifier}/billing")
public class PlatformTenantBillingController {

    private final PlatformTenantBillingService billingService;

    public PlatformTenantBillingController(PlatformTenantBillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping
    public ResponseEntity<?> getSummary(@PathVariable String identifier) {
        return ResponseEntity.ok(billingService.getSummary(identifier));
    }

    @GetMapping("/charges")
    public ResponseEntity<?> getCharges(@PathVariable String identifier) {
        return ResponseEntity.ok(billingService.getCharges(identifier));
    }

    @PostMapping("/charges")
    public ResponseEntity<?> createCharge(@PathVariable String identifier,
            @RequestBody PlatformTenantChargeRequest request) {
        return ResponseEntity.ok(billingService.createCharge(identifier, request));
    }

    @PutMapping("/charges/{chargeId}")
    public ResponseEntity<?> updateCharge(@PathVariable String identifier, @PathVariable Long chargeId,
            @RequestBody PlatformTenantChargeRequest request) {
        return ResponseEntity.ok(billingService.updateCharge(identifier, chargeId, request));
    }

    @DeleteMapping("/charges/{chargeId}")
    public ResponseEntity<?> deleteCharge(@PathVariable String identifier, @PathVariable Long chargeId) {
        billingService.deleteCharge(identifier, chargeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/payments")
    public ResponseEntity<?> getPayments(@PathVariable String identifier) {
        return ResponseEntity.ok(billingService.getPayments(identifier));
    }

    @PostMapping("/payments")
    public ResponseEntity<?> createPayment(@PathVariable String identifier,
            @RequestBody PlatformTenantPaymentRequest request) {
        return ResponseEntity.ok(billingService.createPayment(identifier, request));
    }

    @PutMapping("/payments/{paymentId}")
    public ResponseEntity<?> updatePayment(@PathVariable String identifier, @PathVariable Long paymentId,
            @RequestBody PlatformTenantPaymentRequest request) {
        return ResponseEntity.ok(billingService.updatePayment(identifier, paymentId, request));
    }

    @DeleteMapping("/payments/{paymentId}")
    public ResponseEntity<?> deletePayment(@PathVariable String identifier, @PathVariable Long paymentId) {
        billingService.deletePayment(identifier, paymentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/alert")
    public ResponseEntity<?> getAlert(@PathVariable String identifier) {
        return ResponseEntity.of(billingService.getAlert(identifier));
    }

    @PutMapping("/alert")
    public ResponseEntity<?> updateAlert(@PathVariable String identifier,
            @RequestBody PlatformTenantBillingAlertRequest request) {
        return ResponseEntity.ok(billingService.updateAlert(identifier, request));
    }
}
