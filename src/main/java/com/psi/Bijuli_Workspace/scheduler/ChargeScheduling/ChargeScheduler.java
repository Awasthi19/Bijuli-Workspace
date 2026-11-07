package com.psi.Bijuli_Workspace.scheduler.ChargeScheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Component
public class ChargeScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ChargeScheduler.class);

    private final ChargeProcessingService chargeProcessingService;
    private final TenantProperties tenantProperties;

    public ChargeScheduler(ChargeProcessingService chargeProcessingService, TenantProperties tenantProperties) {
        this.chargeProcessingService = chargeProcessingService;
        this.tenantProperties = tenantProperties;
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void applyRecurringChargesForAllTenants() {
        for (String tenantId : tenantProperties.getSchemas()) {
            try {
                runForTenant(tenantId);
            } catch (Exception e) {
                logger.error("ChargeScheduler failure for tenant {}: {}", tenantId, e.getMessage(), e);
            }
        }
    }

    /*
     * =====================================
     * Core runner
     * =====================================
     */
    /**
     * Runs the recurring charge process for one tenant using the current BS date.
     *
     * <p>This is public so the same execution path can be triggered manually by
     * an authenticated tenant request.</p>
     */
    public void runForTenant(String tenantId) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("Tenant context is required to run recurring charges");
        }

        logger.info("Recurring charge job started for tenant {}", tenantId);
        try {
            BSDate bsDate = BSDateConverter.getCurrentBSDate();

            TenantContext.setTenant(tenantId);
            chargeProcessingService.applyRecurringChargesForTenant(
                    tenantId,
                    bsDate.getBsYear(),
                    bsDate.getBsMonth(),
                    bsDate.getBsDay());
        } finally {
            TenantContext.clear();
        }
    }
}
