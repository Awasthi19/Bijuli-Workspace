package com.psi.Bijuli_Workspace.scheduler.NepalPaySettlementScheduling;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.RestClientConfig;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.utils.NepalPayReportUtil;

@Service
public class NepalPaySettlementProcessingService {
    
    private static final Logger logger = LoggerFactory.getLogger(NepalPaySettlementProcessingService.class);
    
    private final CustomerQRRepository customerQRRepository;
    private final PaymentService paymentService;
    private final RestClientConfig restClientConfig;
    private final NepalPayConfigurationProperties nepalPayConfig;
    
    
    public NepalPaySettlementProcessingService(
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService,
            RestClientConfig restClientConfig,
            NepalPayConfigurationProperties nepalPayConfig) {
        this.customerQRRepository = customerQRRepository;
        this.paymentService = paymentService;
        this.restClientConfig = restClientConfig;
        this.nepalPayConfig = nepalPayConfig;
    }
    
    @Transactional
    public void processTenantQrs(String tenant) {
        List<CustomerQR> unpaidQrs = customerQRRepository.findAllByStatus(CustomerQR.QRStatus.UNPAID);
        logger.info("Tenant {}: Found {} unpaid QRs", tenant, unpaidQrs.size());
        
        for (CustomerQR qr : unpaidQrs) {
            try {
                NepalPayReportUtil.getSingleTransactionReport(
                        qr.getValidationTraceId(),
                        tenant,
                        restClientConfig.restClientForTenant(tenant),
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