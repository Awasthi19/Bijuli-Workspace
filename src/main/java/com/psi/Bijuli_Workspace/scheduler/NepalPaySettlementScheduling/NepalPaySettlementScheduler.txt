package com.psi.Bijuli_Workspace.scheduler.NepalPaySettlementScheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.tenant.TenantContext;

@Component
public class NepalPaySettlementScheduler {

    private static final Logger logger = LoggerFactory.getLogger(NepalPaySettlementScheduler.class);

    private final NepalPaySettlementProcessingService nepalPaySettlementProcessingService;

    public NepalPaySettlementScheduler(NepalPaySettlementProcessingService nepalPaySettlementProcessingService) {
        this.nepalPaySettlementProcessingService = nepalPaySettlementProcessingService;
    }

    // Runs every day at 23:35 PM for tenant1
    @Scheduled(cron = "0 35 23 * * *")
    public void runForTenant1() {
        runForTenant("tenant1");
    }

    // Runs every day at 23:45 PM for tenant2
    @Scheduled(cron = "0 45 23 * * *")
    public void runForTenant2() {
        runForTenant("tenant2");
    }

    // Runs every day at 23:55 PM for tenant3
    @Scheduled(cron = "0 55 23 * * *")
    public void runForTenant3() {
        runForTenant("tenant3");
    }

    private void runForTenant(String tenant) {
        logger.info("NepalPaySettlementScheduler started for tenant {}", tenant);
        try {
            TenantContext.setTenant(tenant);
            nepalPaySettlementProcessingService.processTenantQrs(tenant);
        } catch (Exception e) {
            logger.error("Error processing tenant {}: {}", tenant, e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }
}