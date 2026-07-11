package com.psi.Bijuli_Workspace.scheduler.ChargeScheduling;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Component
public class ChargeScheduler {

    private final ChargeProcessingService chargeProcessingService;
    private final TenantProperties tenantProperties;

    public ChargeScheduler(ChargeProcessingService chargeProcessingService, TenantProperties tenantProperties) {
        this.chargeProcessingService = chargeProcessingService;
        this.tenantProperties = tenantProperties;
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void applyRecurringChargesForAllTenants() {
        for (String tenantId : tenantProperties.getSchemas()) {
            runForTenant(tenantId);
        }
    }

    /*
     * =====================================
     * Core runner
     * =====================================
     */
    private void runForTenant(String tenantId) {

        System.out.println("Recurring Charge Job started for " + tenantId);

        try {
            BSDate bsDate = BSDateConverter.getCurrentBSDate();

            try {
                TenantContext.setTenant(tenantId);
                chargeProcessingService.applyRecurringChargesForTenant(
                        tenantId,
                        bsDate.getBsYear(),
                        bsDate.getBsMonth(),
                        bsDate.getBsDay());
            } finally {
                TenantContext.clear();
            }

        } catch (Exception e) {
            System.err.println(
                    " ChargeScheduler failure for tenant "
                            + tenantId + " : " + e.getMessage());
        }
    }
}
