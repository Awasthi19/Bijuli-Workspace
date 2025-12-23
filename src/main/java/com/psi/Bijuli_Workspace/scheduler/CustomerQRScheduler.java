package com.psi.Bijuli_Workspace.scheduler;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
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
    private final NepalPayConfigurationProperties nepalPayConfig;

    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";
    private final List<String> tenantIds = Arrays.asList("tenant1");

    // Manual constructor
    public CustomerQRScheduler(CustomerQRRepository customerQRRepository,
            PaymentService paymentService,
            RestClient restClient,
            NepalPayConfigurationProperties nepalPayConfig) {
        this.customerQRRepository = customerQRRepository;
        this.paymentService = paymentService;
        this.restClient = restClient;
        this.nepalPayConfig = nepalPayConfig;
    }

    // Runs at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void validateAndCleanPayments() {
        System.out.println("🌙 Midnight Job: Starting validation for all tenants...");

        tenantIds.forEach(tenantId -> {
            try {
                // Set the tenant context
                TenantContext.setTenant(tenantId);

                validateAndCleanPaymentsForCurrentTenant(tenantId);

            } catch (Exception e) {
                System.err.println("🚨 Error processing tenant " + tenantId + ": " + e.getMessage());
            } finally {
                // Clear tenant context after each tenant
                TenantContext.clear();
            }
        });
    }

    private void validateAndCleanPaymentsForCurrentTenant(String tenantId) {
        List<CustomerQR> unpaidList = customerQRRepository.findAllByStatus(CustomerQR.QRStatus.UNPAID);

        for (CustomerQR qr : unpaidList) {
            try {
                SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
                queryDto.setValidationTraceId(qr.getValidationTraceId());
                queryDto.setMerchantId(nepalPayConfig.getMerchant().getMerchantId());
                queryDto.setAcquirerId(nepalPayConfig.getMerchant().getAcquirerId());

                TransactionReportResponseDto response = restClient.post()
                        .uri(REPORT_API_ENDPOINT)
                        .body(queryDto)
                        .retrieve()
                        .body(TransactionReportResponseDto.class);

                if (response != null && "SUCCESS".equalsIgnoreCase(response.getResponseStatus())) {

                    String idempotencyKey = "NEPALPAY-" + qr.getValidationTraceId();

                    paymentService.processPaymentIdempotent(
                            idempotencyKey,
                            "/scheduler/nepalpay/" + qr.getValidationTraceId(),
                            qr.getCustomerId(),
                            BigDecimal.valueOf(qr.getAmount()),
                            "ONLINE",
                            "NEPALPAY");

                    qr.setStatus(CustomerQR.QRStatus.PAID);
                    customerQRRepository.save(qr);

                    System.out.println(
                            "✅ Payment processed for QR: " + qr.getValidationTraceId() + " (Tenant: " + tenantId + ")");
                }
            } catch (Exception e) {
                System.err.println("🚨 Error validating QR: " + qr.getValidationTraceId() +
                        " for tenant " + tenantId + " — " + e.getMessage());
            }
        }
        customerQRRepository.deleteAllByStatus(CustomerQR.QRStatus.PAID);

    }
}