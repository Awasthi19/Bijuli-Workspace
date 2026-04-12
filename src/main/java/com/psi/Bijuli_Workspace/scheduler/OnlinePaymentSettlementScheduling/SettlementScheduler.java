package com.psi.Bijuli_Workspace.scheduler.OnlinePaymentSettlementScheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.tenant.TenantContext;

@Component
public class SettlementScheduler {

    private static final Logger logger = LoggerFactory.getLogger(SettlementScheduler.class);

    private final SettlementProcessingService settlementProcessingService;

    public SettlementScheduler(SettlementProcessingService settlementProcessingService) {
        this.settlementProcessingService = settlementProcessingService;
    }

    // run every 5 minutes
    @Scheduled(cron = "0 */5 * * * *")
    public void runForTenant1() {
        runForTenant("tenant1");
    }

    @Scheduled(cron = "0 20 23 * * *")
    public void runForTenant2() {
        runForTenant("tenant2");
    }

    @Scheduled(cron = "0 30 23 * * *")
    public void runForTenant3() {
        runForTenant("tenant3");
    }

    private void runForTenant(String tenant) {
        logger.info("SettlementScheduler started for tenant {}", tenant);
        try {
            TenantContext.setTenant(tenant);
            settlementProcessingService.processTenantQrs(tenant);
        } catch (Exception e) {
            logger.error("Error processing tenant {}: {}", tenant, e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }
}