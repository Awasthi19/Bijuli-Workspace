package com.psi.Bijuli_Workspace.platform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.platform.service.PlatformTenantService;

@RestController
@RequestMapping("/api/platform/public/tenants")
public class PublicPlatformTenantController {

    private final PlatformTenantService platformTenantService;

    public PublicPlatformTenantController(PlatformTenantService platformTenantService) {
        this.platformTenantService = platformTenantService;
    }

    @GetMapping("/online-payment-enabled")
    public ResponseEntity<?> getOnlinePaymentEnabledTenants() {
        return ResponseEntity.ok(platformTenantService.getOnlinePaymentEnabledTenants());
    }

    @GetMapping("/online-payment-enabled/biddhut")
    public ResponseEntity<?> getOnlinePaymentEnabledBiddhutTenants() {
        return ResponseEntity.ok(platformTenantService
                .getOnlinePaymentEnabledTenantsByUtilityType(PlatformTenantService.BIDDHUT));
    }

    @GetMapping("/online-payment-enabled/khanepani")
    public ResponseEntity<?> getOnlinePaymentEnabledKhanepaniTenants() {
        return ResponseEntity.ok(platformTenantService
                .getOnlinePaymentEnabledTenantsByUtilityType(PlatformTenantService.KHANEPANI));
    }
}
