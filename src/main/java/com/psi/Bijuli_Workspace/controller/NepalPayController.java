package com.psi.Bijuli_Workspace.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeTransactionRequestDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.GenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.utils.NepalPayWebSocketClient;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

import jakarta.websocket.ContainerProvider;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

@RestController
@RequestMapping("/api/onlinepay/nepalpay")
public class NepalPayController {

    private static final Logger logger = LoggerFactory.getLogger(NepalPayController.class);

    private final RestClient restClient;
    private final CustomerQRRepository customerQRRepository;

    public NepalPayController(RestClient restClient, CustomerQRRepository customerQRRepository) {
        this.restClient = restClient;
        this.customerQRRepository = customerQRRepository;
    }

    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";
    private static final String GENERATE_QR_API_ENDPOINT = "/qr/generateQR";

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/generate-qr")
    public ResponseEntity<GenerateQrResponse> generateQR(
            @RequestParam String transactionAmount,
            @RequestParam Long customerId, @RequestParam String tenant) {

        LocalDate today = LocalDate.now();

        // // 1. Check if QR already exists for today
        // Optional<CustomerQR> existingQR =
        // customerQRRepository.findByCustomerIdAndCreatedDate(customerId, today);
        // if (existingQR.isPresent()) {
        // CustomerQR qr = existingQR.get();
        // logger.info("Found existing QR for customerId: {}, status: {}", customerId,
        // qr.getStatus());
        // if ("UNPAID".equalsIgnoreCase(qr.getStatus())) {
        // GenerateQrResponse reusedResponse = new GenerateQrResponse();
        // reusedResponse
        // .setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd
        // HH:mm:ss")));
        // reusedResponse.setResponseStatus("SUCCESS");
        // reusedResponse.setResponseMessage("Reusing existing QR for today");

        // Map<String, String> data = new HashMap<>();
        // data.put("qrString", qr.getQrString());
        // data.put("validationTraceId", qr.getValidationTraceId());
        // reusedResponse.setData(data);

        // return ResponseEntity.ok(reusedResponse);
        // }
        // }

        // 2. Generate new QR using NepalPay API
        try {
            logger.info("Generating new QR for customerId: {}, transactionAmount: {}", customerId,
                    transactionAmount);
            Map<String, Object> body = getDefaultRequestBody();

            // body.put("transactionAmount", transactionAmount);
            // String billNumber = (String) body.get("billNumber");

            // // Generate raw token string
            // String tokenString = String.join(",",
            // (String) body.get("acquirerId"),
            // (String) body.get("merchantId"),
            // String.valueOf(body.get("merchantCategoryCode")),
            // String.valueOf(body.get("transactionCurrency")),
            // transactionAmount,
            // billNumber,
            // userId);

            // // Generate SHA-256 hash of the token string
            // String hashedToken = HashUtil.generateSHA256(tokenString);
            // body.put("token", hashedToken);

            Map<String, Object> responseBody = restClient.post()
                    .uri(GENERATE_QR_API_ENDPOINT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (responseBody == null) {
                throw new RuntimeException("Empty response from NepalPay API");
            }

            Map<String, String> responseData = (Map<String, String>) responseBody.get("data");

            GenerateQrResponse connectIpsResponse = new GenerateQrResponse(
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    (String) responseBody.get("responseCode"),
                    (String) responseBody.get("responseStatus"),
                    (String) responseBody.get("responseMessage"),
                    responseData != null ? Map.of(
                            "qrString", responseData.get("qrString"),
                            "validationTraceId", responseData.get("validationTraceId")) : new HashMap<>());

            // 3. Save to DB if success
            if ("SUCCESS".equalsIgnoreCase(connectIpsResponse.getResponseStatus()) && responseData != null) {
                try {
                    TenantContext.setTenant(tenant);

                    CustomerQR newQR = new CustomerQR();
                    newQR.setCustomerId(customerId);
                    newQR.setQrString(responseData.get("qrString"));
                    newQR.setValidationTraceId(responseData.get("validationTraceId"));
                    newQR.setAmount(Integer.valueOf(transactionAmount));
                    newQR.setCreatedDate(today);
                    newQR.setStatus("UNPAID");
                    customerQRRepository.save(newQR);
                } finally {
                    TenantContext.clear();
                }
            }

            return ResponseEntity.ok(connectIpsResponse);

        } catch (Exception e) {
            logger.error("Failed to generate QR: {}", e.getMessage(), e);
            GenerateQrResponse errorResponse = new GenerateQrResponse();
            errorResponse.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            errorResponse.setResponseStatus("ERROR");
            errorResponse.setResponseMessage("Failed to generate QR: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    private Map<String, Object> getDefaultRequestBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("pointOfInitialization", 12);
        body.put("acquirerId", "00002501");
        body.put("merchantId", "2501ELFDRY2");
        body.put("merchantName", "Plazma Tech");
        body.put("merchantCategoryCode", 4121);
        body.put("merchantCountry", "NP");
        body.put("merchantCity", "Kathmandu");
        body.put("merchantPostalCode", "4600");
        body.put("merchantLanguage", "en");
        body.put("transactionCurrency", 524);
        body.put("transactionAmount", "10.00");
        body.put("valueOfConvenienceFeeFixed", "0.00");
        body.put("billNumber", "012345");
        body.put("referenceLabel", null);
        body.put("mobileNo", null);
        body.put("storeLabel", "Store1");
        body.put("terminalLabel", "Terminal1");
        body.put("purposeOfTransaction", "Bill payment");
        body.put("additionalConsumerDataRequest", null);
        body.put("loyaltyNumber", null);
        body.put("token",
                "a1e0pTCtdgqny2BBPgKT/9EaLrRA0J99PYlNyjM5887nkebzvaKtsHT/aciZxXmqsnYMnktXJmseFIsiyE+06476RXrQaCNLEZ4LvsraSz5VWrb/ysA5HgFMqcXyRVCYkC4Ye5Uqbi87wbEyj1bb6Cb2yqDAOGm4uGmn7T5W9Gc=");
        return body;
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
                    latch, response, error, requestId);

            URI serverEndpointURI = new URI("wss://devws.nepalpay.com.np/nqrws");
            Session session = container.connectToServer(client, serverEndpointURI);

            // Wait for up to 3 minutes to receive the expected status
            boolean responseReceived = latch.await(3, TimeUnit.MINUTES);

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
                handleSuccessfulTransaction(jsonResponse.get("request_id").asText(), tenant);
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
        queryDto.setMerchantId("2501ELFDRY2");
        queryDto.setAcquirerId("00002501");

        TransactionReportResponseDto response = restClient.post()
                .uri(REPORT_API_ENDPOINT)
                .body(queryDto)
                .retrieve()
                .body(TransactionReportResponseDto.class);

        if (response != null && response.getResponseStatus().equalsIgnoreCase("SUCCESS")) {
            handleSuccessfulTransaction(requestId, tenant);
        }

        return response;
    }

    private void handleSuccessfulTransaction(String validationTraceId, String tenant) {
        try {
            TenantContext.setTenant(tenant);

            CustomerQR customerQR = customerQRRepository.findByValidationTraceId(validationTraceId)
                    .orElseThrow(
                            () -> new RuntimeException("No QR found with validationTraceId: " + validationTraceId));

            customerQR.setStatus("PAID");
            customerQRRepository.save(customerQR);

            paymentService.processPayment(
                    customerQR.getCustomerId(),
                    BigDecimal.valueOf(customerQR.getAmount()),
                    "ONLINE",
                    "NEPALPAY");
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
        queryDto.setMerchantId("2501ELFDRY2");
        queryDto.setAcquirerId("00002501");

        TransactionReportResponseDto response = restClient.post()
                .uri(REPORT_API_ENDPOINT)
                .body(queryDto)
                .retrieve()
                .body(TransactionReportResponseDto.class);
        return response;
    }
}
