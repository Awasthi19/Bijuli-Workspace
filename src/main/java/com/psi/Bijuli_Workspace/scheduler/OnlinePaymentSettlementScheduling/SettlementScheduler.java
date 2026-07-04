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

    @Scheduled(cron = "0 20 23 * * *")
    public void runForTenant1() {
        runForTenant("tenant1");
    }

    @Scheduled(cron = "0 30 23 * * *")
    public void runForTenant2() {
        runForTenant("tenant2");
    }

    @Scheduled(cron = "0 40 23 * * *")
    public void runForTenant3() {
        runForTenant("tenant3");
    }

    @Scheduled(cron = "0 50 23 * * *")
    public void runForTenant4() {
        runForTenant("tenant4");
    }

    @Scheduled(cron = "0 55 23 * * *")
    public void runForTenant5() {
        runForTenant("tenant5");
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