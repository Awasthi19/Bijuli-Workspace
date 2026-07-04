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
    public void applyRecurringChargesTenant1() {
        runForTenant("tenant1");
    }

    // Tenant 2 → 1:15 AM daily
    @Scheduled(cron = "0 15 1 * * *")
    public void applyRecurringChargesTenant2() {
        runForTenant("tenant2");
    }

    // Tenant 3 → 1:30 AM daily
    @Scheduled(cron = "0 30 1 * * *")
    public void applyRecurringChargesTenant3() {
        runForTenant("tenant3");
    }

    // Tenant 4 → 1:45 AM daily
    @Scheduled(cron = "0 45 1 * * *")
    public void applyRecurringChargesTenant4() {
        runForTenant("tenant4");
    }

    // Tenant 5 → 2:00 AM daily
    @Scheduled(cron = "0 0 2 * * *")
    public void applyRecurringChargesTenant5() {
        runForTenant("tenant5");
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