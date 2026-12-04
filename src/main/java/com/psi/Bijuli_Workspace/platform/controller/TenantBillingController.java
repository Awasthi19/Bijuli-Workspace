package com.psi.Bijuli_Workspace.platform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.platform.service.PlatformTenantBillingService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/platform/tenant/billing")
public class TenantBillingController {

    private final PlatformTenantBillingService billingService;

    public TenantBillingController(PlatformTenantBillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping
    public ResponseEntity<?> getSummary() {
        return ResponseEntity.ok(billingService.getSummary(currentTenant()));
    }

    @GetMapping("/charges")
    public ResponseEntity<?> getCharges() {
        return ResponseEntity.ok(billingService.getCharges(currentTenant()));
    }

    @GetMapping("/payments")
    public ResponseEntity<?> getPayments() {
        return ResponseEntity.ok(billingService.getPayments(currentTenant()));
    }

    @GetMapping("/alert")
    public ResponseEntity<?> getAlert() {
        return ResponseEntity.of(billingService.getAlert(currentTenant()));
    }

    private String currentTenant() {
        String tenant = TenantContext.getTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Tenant context is required");
        }
        return tenant;
    }
}
