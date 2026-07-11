package com.psi.Bijuli_Workspace.scheduler.OnlinePaymentSettlementScheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@Component
public class SettlementScheduler {

    private static final Logger logger = LoggerFactory.getLogger(SettlementScheduler.class);

    private final SettlementProcessingService settlementProcessingService;
    private final TenantProperties tenantProperties;

    public SettlementScheduler(SettlementProcessingService settlementProcessingService, TenantProperties tenantProperties) {
        this.settlementProcessingService = settlementProcessingService;
        this.tenantProperties = tenantProperties;
    }

    @Scheduled(cron = "0 20 23 * * *")
    public void runForAllTenants() {
        for (String tenant : tenantProperties.getSchemas()) {
            runForTenant(tenant);
        }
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
