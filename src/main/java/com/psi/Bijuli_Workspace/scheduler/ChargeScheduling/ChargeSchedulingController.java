package com.psi.Bijuli_Workspace.scheduler.ChargeScheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/charge-scheduling")
public class ChargeSchedulingController {

    private static final Logger logger = LoggerFactory.getLogger(ChargeSchedulingController.class);

    private final ChargeScheduler chargeScheduler;

    public ChargeSchedulingController(ChargeScheduler chargeScheduler) {
        this.chargeScheduler = chargeScheduler;
    }

    /**
     * Manually runs recurring charges for the tenant associated with the
     * authenticated request. The tenant must come from TenantContext; callers
     * cannot choose a tenant through the request body or URL.
     */
    @PostMapping("/run")
    public ResponseEntity<String> runForCurrentTenant() {
        String tenantId = TenantContext.getTenant();
        if (tenantId == null || tenantId.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Tenant context is required to run recurring charges");
        }

        try {
            chargeScheduler.runForTenant(tenantId);
            return ResponseEntity.ok("Recurring charges processed for tenant " + tenantId);
        } catch (Exception e) {
            logger.error("Manual recurring charge run failed for tenant {}: {}", tenantId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to process recurring charges: " + e.getMessage());
        }
    }
}
