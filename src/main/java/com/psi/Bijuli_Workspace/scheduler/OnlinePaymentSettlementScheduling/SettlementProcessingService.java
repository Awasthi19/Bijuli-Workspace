package com.psi.Bijuli_Workspace.scheduler.OnlinePaymentSettlementScheduling;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.config.FonepayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.RestClientConfig;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.FonepayService;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.utils.NepalPayReportUtil;

@Service
public class SettlementProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(SettlementProcessingService.class);

    private final CustomerQRRepository customerQRRepository;
    private final FonepayService fonepayService;
    private final PaymentService paymentService;
    private final RestClientConfig restClientConfig;
    private final NepalPayConfigurationProperties nepalPayConfig;
    private final FonepayConfigurationProperties fonepayConfig;

    public SettlementProcessingService(
            CustomerQRRepository customerQRRepository,
            FonepayService fonepayService,
            PaymentService paymentService,
            RestClientConfig restClientConfig,
            NepalPayConfigurationProperties nepalPayConfig,
            FonepayConfigurationProperties fonepayConfig) {
        this.customerQRRepository = customerQRRepository;
        this.fonepayService = fonepayService;
        this.paymentService = paymentService;
        this.restClientConfig = restClientConfig;
        this.nepalPayConfig = nepalPayConfig;
        this.fonepayConfig = fonepayConfig;
    }

    @Transactional
    public void processTenantQrs(String tenant) {

        List<CustomerQR> unpaidQrs = customerQRRepository.findAllByStatus(CustomerQR.QRStatus.UNPAID);
        logger.info("Tenant {}: Found {} unpaid QRs", tenant, unpaidQrs.size());

        // 1. Check payment status for each QR based on its own payment method
        for (CustomerQR qr : unpaidQrs) {
            try {
                checkPaymentStatus(qr, tenant);
            } catch (Exception e) {
                logger.error("Tenant {}: Failed processing QR {} [{}]: {}",
                        tenant, qr.getValidationTraceId(), qr.getPaymentMethod(), e.getMessage(), e);
            }
        }

        // 2. Re-fetch still unpaid QRs and mark expired ones
        List<CustomerQR> stillUnpaidQrs = customerQRRepository.findAllByStatus(CustomerQR.QRStatus.UNPAID);
        LocalDateTime now = LocalDateTime.now();
        List<CustomerQR> expiredQrs = new ArrayList<>();

        for (CustomerQR qr : stillUnpaidQrs) {
            if (qr.getExpiresAt() != null && qr.getExpiresAt().isBefore(now)) {
                qr.setStatus(CustomerQR.QRStatus.EXPIRED);
                expiredQrs.add(qr);
                logger.info("Tenant {}: Marking QR {} [{}] as EXPIRED",
                        tenant, qr.getValidationTraceId(), qr.getPaymentMethod());
            }
        }

        if (!expiredQrs.isEmpty()) {
            customerQRRepository.saveAll(expiredQrs);
            logger.info("Tenant {}: Marked {} QRs as EXPIRED", tenant, expiredQrs.size());
        }

        // 3. Cleanup all paid QRs
        customerQRRepository.deleteAllByStatus(CustomerQR.QRStatus.PAID);
        logger.info("Tenant {}: Cleaned PAID QRs", tenant);
    }

    private void checkPaymentStatus(CustomerQR qr, String tenant) {
        switch (qr.getPaymentMethod()) {
            case FONEPAY -> {
                if (!hasFonepayConfig(tenant)) {
                    logger.info("Tenant {}: Skipping Fonepay QR {} because no config exists",
                            tenant, qr.getValidationTraceId());
                    return;
                }
                fonepayService.checkQrPaymentStatus(qr.getValidationTraceId(), tenant);
            }
            case NEPALPAY -> {
                if (!hasNepalPayConfig(tenant)) {
                    logger.info("Tenant {}: Skipping NepalPay QR {} because no config exists",
                            tenant, qr.getValidationTraceId());
                    return;
                }
                NepalPayReportUtil.getSingleTransactionReport(
                        qr.getValidationTraceId(),
                        tenant,
                        restClientConfig.restClientForTenant(tenant),
                        nepalPayConfig,
                        customerQRRepository,
                        paymentService);
            }
            default ->
                logger.warn("Tenant {}: Skipping QR {} - no settlement handler for payment method: {}",
                        tenant, qr.getValidationTraceId(), qr.getPaymentMethod());
        }
    }

    private boolean hasNepalPayConfig(String tenant) {
        return nepalPayConfig.getTenants() != null && nepalPayConfig.getTenants().containsKey(tenant);
    }

    private boolean hasFonepayConfig(String tenant) {
        return fonepayConfig.getTenants() != null && fonepayConfig.getTenants().containsKey(tenant);
    }
}
