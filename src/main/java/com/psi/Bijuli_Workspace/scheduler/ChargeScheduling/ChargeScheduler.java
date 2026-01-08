package com.psi.Bijuli_Workspace.scheduler.ChargeScheduling;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Component
public class ChargeScheduler {

    private final ChargeProcessingService chargeProcessingService;

    public ChargeScheduler(ChargeProcessingService chargeProcessingService) {
        this.chargeProcessingService = chargeProcessingService;
    }

    /*
     * =====================================
     * Tenant-specific schedulers
     * =====================================
     */

    // Tenant 1 → 1:00 AM daily
    @Scheduled(cron = "0 0 1 * * *")
    public void applyMonthlyRecurringChargesTenant1() {
        runForTenant("tenant1");
    }

    // Tenant 2 → 1:15 AM daily
    @Scheduled(cron = "0 15 1 * * *")
    public void applyMonthlyRecurringChargesTenant2() {
        runForTenant("tenant2");
    }

    /*
     * =====================================
     * Core runner
     * =====================================
     */
    private void runForTenant(String tenantId) {

        System.out.println(" Monthly Recurring Charge Job started for " + tenantId);

        try {
            BSDate bsDate = BSDateConverter.getCurrentBSDate();

            // Run only on BS day 22
            if (bsDate.getBsDay() != 22) {
                return;
            }

            try {
                TenantContext.setTenant(tenantId);
                chargeProcessingService.applyRecurringChargesForTenant(
                        tenantId,
                        bsDate.getBsYear(),
                        bsDate.getBsMonth());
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