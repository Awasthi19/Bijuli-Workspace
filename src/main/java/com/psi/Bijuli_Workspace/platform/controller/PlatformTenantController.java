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
import java.util.List;

import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantUpdateRequest;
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

    @PostMapping("/tenants/dummy")
    public ResponseEntity<?> createDummyTenant(@RequestBody DummyPlatformTenantRequest request) {
        return ResponseEntity.ok(platformTenantService.createDummyTenant(request));
    }

    @PostMapping("/dummy-tenants/bulk")
    public ResponseEntity<?> createDummyTenants(@RequestBody List<DummyPlatformTenantRequest> requests) {
        return ResponseEntity.ok(platformTenantService.createDummyTenants(requests));
    }

    @PutMapping("/dummy-tenants/bulk/replace")
    public ResponseEntity<?> replaceDummyTenants(@RequestBody List<DummyPlatformTenantRequest> requests) {
        return ResponseEntity.ok(platformTenantService.replaceDummyTenants(requests));
    }

    @GetMapping("/dummy-tenants")
    public ResponseEntity<?> getDummyTenants() {
        return ResponseEntity.ok(platformTenantService.getDummyTenants());
    }

    @PutMapping("/dummy-tenants/bulk")
    public ResponseEntity<?> updateDummyTenants(@RequestBody List<DummyPlatformTenantUpdateRequest> requests) {
        return ResponseEntity.ok(platformTenantService.updateDummyTenants(requests));
    }

    @DeleteMapping("/dummy-tenants/bulk")
    public ResponseEntity<?> deleteDummyTenants(@RequestBody List<Long> ids) {
        platformTenantService.deleteDummyTenants(ids);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/dummy-tenants/{id}")
    public ResponseEntity<?> updateDummyTenant(@PathVariable Long id,
            @RequestBody DummyPlatformTenantRequest request) {
        return ResponseEntity.ok(platformTenantService.updateDummyTenant(id, request));
    }

    @DeleteMapping("/dummy-tenants/{id}")
    public ResponseEntity<?> deleteDummyTenant(@PathVariable Long id) {
        platformTenantService.deleteDummyTenant(id);
        return ResponseEntity.noContent().build();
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
