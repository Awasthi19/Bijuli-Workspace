package com.psi.Bijuli_Workspace.utils;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties.TenantConfig;
import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;

public class NepalPayReportUtil {

    private static final Logger logger = LoggerFactory.getLogger(NepalPayReportUtil.class);
    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";

    private NepalPayReportUtil() {
        // Prevent instantiation
    }

    /**
     * Gets single transaction report and processes successful transactions
     */
    public static TransactionReportResponseDto getSingleTransactionReport(
            String requestId,
            String tenant,
            RestClient restClient,
            NepalPayConfigurationProperties nepalPayConfig,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) {

        try {
            if (requestId == null || requestId.isBlank()) {
                throw new IllegalArgumentException("RequestId cannot be null or empty");
            }

            SingleTransactionQueryDto queryDto = buildSingleTransactionQuery(requestId, tenant, nepalPayConfig);

            TransactionReportResponseDto response = restClient.post()
                    .uri(REPORT_API_ENDPOINT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(queryDto)
                    .retrieve()
                    .body(TransactionReportResponseDto.class);

            if (response == null) {
                throw new RuntimeException("Empty response from NepalPay transaction report API");
            }

            // Handle successful transactions
            if ("SUCCESS".equalsIgnoreCase(response.getResponseStatus())) {
                handleSuccessfulTransaction(requestId, tenant, customerQRRepository, paymentService);
            }

            return response;

        } catch (Exception e) {
            logger.error("Failed to get single transaction report for requestId {}: {}", 
                    requestId, e.getMessage(), e);
            throw new RuntimeException("Failed to get transaction report: " + e.getMessage(), e);
        }
    }

    /**
     * Builds the query DTO for single transaction report
     */
    private static SingleTransactionQueryDto buildSingleTransactionQuery(
            String requestId, 
            String tenant,
            NepalPayConfigurationProperties nepalPayConfig) {
        
        TenantConfig tenantConfig = nepalPayConfig.getTenantConfig(tenant);

        SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
        queryDto.setValidationTraceId(requestId);
        queryDto.setMerchantId(tenantConfig.getMerchant().getMerchantId());
        queryDto.setAcquirerId(tenantConfig.getMerchant().getAcquirerId());
        
        return queryDto;
    }

    /**
     * Handles successful transaction processing with proper idempotency
     * CRITICAL: Payment is processed BEFORE marking QR as PAID
     */
    private static void handleSuccessfulTransaction(
            String validationTraceId,
            String tenant,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) throws JsonProcessingException {

            CustomerQR customerQR = customerQRRepository
                    .findByValidationTraceId(validationTraceId)
                    .orElseThrow(() -> new RuntimeException(
                            "No QR found with validationTraceId: " + validationTraceId));

            // Fast exit if already fully processed
            if (customerQR.getStatus() == CustomerQR.QRStatus.PAID) {
                logger.info("QR already processed for validationTraceId: {}", validationTraceId);
                return;
            }

            // Deterministic idempotency key
            String idempotencyKey = "NEPALPAY-" + validationTraceId;

            // FIRST: credit money (idempotent & safe)
            paymentService.processPaymentIdempotent(
                    idempotencyKey,
                    "/nepalpay/confirm/" + validationTraceId,
                    customerQR.getCustomerId(),
                    BigDecimal.valueOf(customerQR.getAmount()),
                    "ONLINE",
                    "NEPALPAY");

            // THEN: mark QR as PAID
            customerQR.setStatus(CustomerQR.QRStatus.PAID);
            customerQRRepository.save(customerQR);

            logger.info("Successfully processed payment for validationTraceId: {}", validationTraceId);
    }
}