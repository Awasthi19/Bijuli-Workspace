package com.psi.Bijuli_Workspace.scheduler;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.tenant.TenantContext; 

@Component
public class CustomerQRScheduler {

    private final CustomerQRRepository customerQRRepository;
    private final PaymentService paymentService;
    private final RestClient restClient;

    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";
    private final List<String> tenantIds = Arrays.asList("tenant1");

    // Manual constructor
    public CustomerQRScheduler(CustomerQRRepository customerQRRepository,
                               PaymentService paymentService,
                               RestClient restClient) {
        this.customerQRRepository = customerQRRepository;
        this.paymentService = paymentService;
        this.restClient = restClient;
    }

    // Runs at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void validateAndCleanPayments() {
        System.out.println("🌙 Midnight Job: Starting validation for all tenants...");

        tenantIds.forEach(tenantId -> {
            try {
                // Set the tenant context
                TenantContext.setTenant(tenantId);
                System.out.println("🏢 Processing tenant: " + tenantId);

                validateAndCleanPaymentsForCurrentTenant(tenantId);

            } catch (Exception e) {
                System.err.println("🚨 Error processing tenant " + tenantId + ": " + e.getMessage());
            } finally {
                // Clear tenant context after each tenant
                TenantContext.clear();
            }
        });

        System.out.println("✅ All tenants processed!");
    }

    private void validateAndCleanPaymentsForCurrentTenant(String tenantId) {
        List<CustomerQR> unpaidList = customerQRRepository.findAllByStatus(CustomerQR.QRStatus.UNPAID);
        System.out.println("📋 Found " + unpaidList.size() + " unpaid QRs for tenant: " + tenantId);

        for (CustomerQR qr : unpaidList) {
            try {
                SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
                queryDto.setValidationTraceId(qr.getValidationTraceId());
                queryDto.setMerchantId("2501ELFDRY2");
                queryDto.setAcquirerId("00002501");

                TransactionReportResponseDto response = restClient.post()
                        .uri(REPORT_API_ENDPOINT)
                        .body(queryDto)
                        .retrieve()
                        .body(TransactionReportResponseDto.class);

                if (response != null && "SUCCESS".equalsIgnoreCase(response.getResponseStatus())) {
                    qr.setStatus(CustomerQR.QRStatus.PAID);
                    customerQRRepository.save(qr);

                    paymentService.processPayment(
                            qr.getCustomerId(),
                            BigDecimal.valueOf(qr.getAmount()),
                            "ONLINE",
                            "NEPALPAY"
                    );

                    System.out.println("✅ Payment processed for QR: " + qr.getValidationTraceId() + " (Tenant: " + tenantId + ")");
                } else {
                    System.out.println("❌ Not paid: " + qr.getValidationTraceId() + " (Tenant: " + tenantId + ")");
                }
            } catch (Exception e) {
                System.err.println("🚨 Error validating QR: " + qr.getValidationTraceId() + 
                                 " for tenant " + tenantId + " — " + e.getMessage());
            }
        }

        System.out.println("🧹 Wiping all CustomerQR entries from DB for tenant: " + tenantId);
        customerQRRepository.deleteAll();
        System.out.println("✅ Cleanup complete for tenant: " + tenantId);
    }
}