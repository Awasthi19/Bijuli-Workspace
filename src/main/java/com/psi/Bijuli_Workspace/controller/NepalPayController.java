package com.psi.Bijuli_Workspace.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeTransactionRequestDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.GenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.service.NepalPayService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/onlinepay/nepalpay")
public class NepalPayController {

    private static final Logger logger = LoggerFactory.getLogger(NepalPayController.class);

    private final NepalPayService nepalPayService;

    public NepalPayController(NepalPayService nepalPayService) {

        this.nepalPayService = nepalPayService;
    }

    @PostMapping("/generate-qr")
    public ResponseEntity<GenerateQrResponse> generateQR(
            @RequestParam String transactionAmount,
            @RequestParam Long customerId,
            @RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);

            logger.info("Received request to generate QR for customerId: {}, amount: {}",
                    customerId, transactionAmount);

            GenerateQrResponse response = nepalPayService.generateQR(transactionAmount, customerId, tenant);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request parameters: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(nepalPayService.createErrorResponse("Invalid parameters: " + e.getMessage()));

        } catch (Exception e) {
            logger.error("Failed to generate QR: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(nepalPayService.createErrorResponse(e.getMessage()));

        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/checkstatus-ws")
    public ResponseEntity<?> checkStatusWs(
            @RequestParam String requestId,
            @RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);

            try {
                JsonNode response = nepalPayService.checkPaymentStatusViaWebSocket(requestId, tenant);
                return ResponseEntity.ok(response);

            } catch (RuntimeException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", e.getMessage()));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/transaction-report/single")
    public TransactionReportResponseDto getSingleTransactionReport(
            @RequestParam String requestId,
            @RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);
            return nepalPayService.getSingleTransactionReport(requestId, tenant);

        } catch (Exception e) {
            throw new RuntimeException("Failed to set tenant context: " + e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/transaction-report/range")
    public TransactionReportResponseDto getDateRangeTransactionReport(
            @RequestBody DateRangeTransactionRequestDto requestDto,
            @RequestParam String tenant) {
        try {
            TenantContext.setTenant(tenant);
            return nepalPayService.getDateRangeTransactionReport(requestDto, tenant);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set tenant context: " + e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }
}
