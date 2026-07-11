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

import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.service.PlatformTenantService;

@RestController
@RequestMapping("/api/platform")
public class PlatformTenantController {

    private final PlatformTenantService platformTenantService;

    public PlatformTenantController(PlatformTenantService platformTenantService) {
        this.platformTenantService = platformTenantService;
    }

    @GetMapping("/tenants")
    public ResponseEntity<?> getTenants() {
        return ResponseEntity.ok(platformTenantService.getAllTenants());
    }

    @PostMapping("/tenants")
    public ResponseEntity<?> createTenant(@RequestBody PlatformTenantRequest request) {
        return ResponseEntity.ok(platformTenantService.createTenant(request));
    }

    @PutMapping("/tenants/{identifier}")
    public ResponseEntity<?> updateTenant(
            @PathVariable String identifier,
            @RequestBody PlatformTenantRequest request) {
        request.setIdentifier(identifier);
        return ResponseEntity.ok(platformTenantService.updateTenant(identifier, request));
    }

    @DeleteMapping("/tenants/{identifier}")
    public ResponseEntity<?> deleteTenant(@PathVariable String identifier) {
        platformTenantService.deleteTenant(identifier);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/tenants/refresh")
    public ResponseEntity<?> refreshTenants() {
        return ResponseEntity.ok(platformTenantService.refreshTenantRegistry());
    }
}
