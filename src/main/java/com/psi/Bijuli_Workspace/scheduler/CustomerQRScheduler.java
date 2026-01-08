package com.psi.Bijuli_Workspace.scheduler;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.NepalPayReportUtil;

@Component
public class CustomerQRScheduler {

    private static final Logger logger = LoggerFactory.getLogger(CustomerQRScheduler.class);

    private final CustomerQRRepository customerQRRepository;
    private final PaymentService paymentService;
    private final RestClient restClient;
    private final NepalPayConfigurationProperties nepalPayConfig;

    public CustomerQRScheduler(
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService,
            RestClient restClient,
            NepalPayConfigurationProperties nepalPayConfig) {
        this.customerQRRepository = customerQRRepository;
        this.paymentService = paymentService;
        this.restClient = restClient;
        this.nepalPayConfig = nepalPayConfig;
    }

    // Runs every day at 12:00 AM for tenant1
    @Scheduled(cron = "0 0 0 * * *")
    public void runForTenant1() {
        runForTenant("tenant1");
    }

    // Runs every day at 12:30 AM for tenant2
    @Scheduled(cron = "0 30 0 * * *")
    public void runForTenant2() {
        runForTenant("tenant2");
    }

    private void runForTenant(String tenant) {
        logger.info("Scheduler started for tenant {}", tenant);
        try {
            TenantContext.setTenant(tenant);
            processTenantQrs(tenant);
        } catch (Exception e) {
            logger.error("Error processing tenant {}: {}", tenant, e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }

    private void processTenantQrs(String tenant) {
        List<CustomerQR> unpaidQrs = customerQRRepository.findAllByStatus(CustomerQR.QRStatus.UNPAID);

        logger.info("Tenant {}: Found {} unpaid QRs", tenant, unpaidQrs.size());

        for (CustomerQR qr : unpaidQrs) {
            try {
                NepalPayReportUtil.getSingleTransactionReport(
                        qr.getValidationTraceId(),
                        tenant,
                        restClient,
                        nepalPayConfig,
                        customerQRRepository,
                        paymentService);
            } catch (Exception e) {
                logger.error(
                        "Failed processing QR {} for tenant {}: {}",
                        qr.getValidationTraceId(),
                        tenant,
                        e.getMessage(),
                        e);
            }
        }

        customerQRRepository.deleteAllByStatus(CustomerQR.QRStatus.PAID);
        logger.info("Tenant {}: Cleaned PAID QRs", tenant);
    }
}
