package com.psi.Bijuli_Workspace.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeTransactionRequestDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.GenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.NepalPayService;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.NepalPayWebSocketClient;

import jakarta.websocket.ContainerProvider;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

@RestController
@RequestMapping("/api/onlinepay/nepalpay")
public class NepalPayController {

    private static final Logger logger = LoggerFactory.getLogger(NepalPayController.class);

    private final RestClient restClient;
    private final CustomerQRRepository customerQRRepository;

    private final NepalPayService nepalPayService;

    private final NepalPayConfigurationProperties nepalPayConfig;

    public NepalPayController(RestClient restClient, CustomerQRRepository customerQRRepository,
            NepalPayService nepalPayService, NepalPayConfigurationProperties nepalPayConfig) {
        this.restClient = restClient;
        this.customerQRRepository = customerQRRepository;
        this.nepalPayService = nepalPayService;
        this.nepalPayConfig = nepalPayConfig;
    }

    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/generate-qr")
    public ResponseEntity<GenerateQrResponse> generateQR(
            @RequestParam String transactionAmount,
            @RequestParam Long customerId,
            @RequestParam String tenant) {

        try {
            logger.info("Received request to generate QR for customerId: {}, amount: {}", customerId,
                    transactionAmount);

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
        }
    }

    @PostMapping("/checkstatus-ws")
    public ResponseEntity<?> checkStatusWs(@RequestParam String requestId, @RequestParam String tenant) {
        try {
            if (requestId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing required parameters"));
            }

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<JsonNode> response = new AtomicReference<>();
            AtomicReference<String> error = new AtomicReference<>();

            NepalPayWebSocketClient client = new NepalPayWebSocketClient(
                    latch, response, error, requestId, nepalPayConfig);

            URI serverEndpointURI = new URI("wss://ws.nepalpay.com.np/nqrws");
            Session session = container.connectToServer(client, serverEndpointURI);

            // Wait for up to 3 minutes to receive the expected status
            boolean responseReceived = latch.await(Long.parseLong(nepalPayConfig.getWebSocket().getConnectionTimeout()),
                    TimeUnit.MINUTES);

            if (session.isOpen()) {
                System.out.println("Closing WebSocket session...");
                session.close();
            }

            if (!responseReceived) {
                return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                        .body(Map.of("error",
                                "Timeout waiting for expected status (ENTR, PARSED, COMPLETED, or FAILED)"));
            }

            if (error.get() != null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", error.get()));
            }

            JsonNode jsonResponse = response.get();

            if (jsonResponse != null && "COMPLETED".equalsIgnoreCase(jsonResponse.get("status").asText())) {
                handleSuccessfulTransaction(requestId, tenant);
            }

            if (response.get() != null) {
                return ResponseEntity.ok(response.get());
            }

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "No valid response received"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    @PostMapping("/transaction-report/single")
    public TransactionReportResponseDto getSingleTransactionReport(
            @RequestParam String requestId, @RequestParam String tenant) {

        SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
        queryDto.setValidationTraceId(requestId);
        queryDto.setMerchantId(nepalPayConfig.getMerchant().getMerchantId());
        queryDto.setAcquirerId(nepalPayConfig.getMerchant().getAcquirerId());

        TransactionReportResponseDto response = restClient.post()
                .uri(REPORT_API_ENDPOINT)
                .body(queryDto)
                .retrieve()
                .body(TransactionReportResponseDto.class);

        if (response != null && response.getResponseStatus() != null
                && response.getResponseStatus().equalsIgnoreCase("SUCCESS")) {
            handleSuccessfulTransaction(requestId, tenant);
        }

        return response;
    }

    private void handleSuccessfulTransaction(String validationTraceId, String tenant) {
        try {
            TenantContext.setTenant(tenant);

            CustomerQR customerQR = customerQRRepository
                    .findByValidationTraceId(validationTraceId)
                    .orElseThrow(
                            () -> new RuntimeException("No QR found with validationTraceId: " + validationTraceId));

            // Fast exit if already fully processed
            if (customerQR.getStatus() == CustomerQR.QRStatus.PAID) {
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

        } catch (JsonProcessingException e) {
            logger.error("Failed to process payment: {}", e.getMessage(), e);
            throw new RuntimeException("Payment processing failed", e);
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/transaction-report/range")
    public TransactionReportResponseDto getDateRangeTransactionReport(
            @RequestBody DateRangeTransactionRequestDto requestDto) {

        DateRangeQueryDto queryDto = new DateRangeQueryDto();
        queryDto.setFromDate(requestDto.getFromDate());
        queryDto.setToDate(requestDto.getToDate());
        queryDto.setMerchantId(nepalPayConfig.getMerchant().getMerchantId());
        queryDto.setAcquirerId(nepalPayConfig.getMerchant().getAcquirerId());

        TransactionReportResponseDto response = restClient.post()
                .uri(REPORT_API_ENDPOINT)
                .body(queryDto)
                .retrieve()
                .body(TransactionReportResponseDto.class);
        return response;
    }
}
