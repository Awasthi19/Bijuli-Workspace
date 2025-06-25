package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeTransactionRequestDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.GenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.NepalPayWebSocketClient;

import jakarta.websocket.ContainerProvider;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

@Service
public class NepalPayService {

    private static final Logger logger = LoggerFactory.getLogger(NepalPayService.class);
    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";

    private final RestClient restClient;
    private final CustomerQRRepository customerQRRepository;
    private final NepalPayConfigurationProperties nepalPayConfig;
    private final QrTokenService qrTokenService;
    private final PaymentService paymentService;

    @Autowired
    public NepalPayService(RestClient restClient, 
                          CustomerQRRepository customerQRRepository,
                          NepalPayConfigurationProperties nepalPayConfig,
                          QrTokenService qrTokenService,
                          PaymentService paymentService) {
        this.restClient = restClient;
        this.customerQRRepository = customerQRRepository;
        this.nepalPayConfig = nepalPayConfig;
        this.qrTokenService = qrTokenService;
        this.paymentService = paymentService;
    }

    /**
     * Generates a QR code for payment
     */
    public GenerateQrResponse generateQR(String transactionAmount, Long customerId, String tenant) {
        LocalDate today = LocalDate.now();

        try {
            logger.info("Generating new QR for customerId: {}, transactionAmount: {}", customerId, transactionAmount);

            Map<String, Object> body = buildRequestBody();
            String formattedAmount = formatAmount(transactionAmount);
            body.put("transactionAmount", formattedAmount);

            String token = generateQrToken(formattedAmount);
            body.put("token", token);

            logger.debug("Generated token: {}", token);
            logRequestBody(body);

            Map<String, Object> responseBody = sendQrGenerationRequest(body);
            GenerateQrResponse response = buildQrResponse(responseBody);

            // Save to DB if successful
            if (isSuccessfulResponse(response)) {
                Map<String, String> responseData = (Map<String, String>) responseBody.get("data");
                saveCustomerQR(customerId, responseData, transactionAmount, today, tenant);
            }

            return response;

        } catch (Exception e) {
            logger.error("Failed to generate QR: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate QR: " + e.getMessage(), e);
        }
    }

    /**
     * Checks payment status using WebSocket connection
     */
    public JsonNode checkPaymentStatusViaWebSocket(String requestId, String tenant) {
        try {
            if (requestId == null) {
                throw new IllegalArgumentException("RequestId cannot be null");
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
                logger.info("Closing WebSocket session...");
                session.close();
            }

            if (!responseReceived) {
                throw new RuntimeException("Timeout waiting for expected status (ENTR, PARSED, COMPLETED, or FAILED)");
            }

            if (error.get() != null) {
                throw new RuntimeException("WebSocket error: " + error.get());
            }

            JsonNode jsonResponse = response.get();

            if (jsonResponse != null && "COMPLETED".equalsIgnoreCase(jsonResponse.get("status").asText())) {
                handleSuccessfulTransaction(jsonResponse.get("request_id").asText(), tenant);
            }

            if (jsonResponse == null) {
                throw new RuntimeException("No valid response received");
            }

            return jsonResponse;

        } catch (Exception e) {
            logger.error("Error checking payment status via WebSocket: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to check payment status: " + e.getMessage(), e);
        }
    }

    /**
     * Gets single transaction report
     */
    public TransactionReportResponseDto getSingleTransactionReport(String requestId, String tenant) {
        try {
            SingleTransactionQueryDto queryDto = buildSingleTransactionQuery(requestId);
            
            TransactionReportResponseDto response = restClient.post()
                    .uri(REPORT_API_ENDPOINT)
                    .body(queryDto)
                    .retrieve()
                    .body(TransactionReportResponseDto.class);

            if (response != null && response.getResponseStatus().equalsIgnoreCase("SUCCESS")) {
                handleSuccessfulTransaction(requestId, tenant);
            }

            return response;
        } catch (Exception e) {
            logger.error("Error getting single transaction report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get transaction report: " + e.getMessage(), e);
        }
    }

    /**
     * Gets transaction report for a date range
     */
    public TransactionReportResponseDto getDateRangeTransactionReport(DateRangeTransactionRequestDto requestDto) {
        try {
            DateRangeQueryDto queryDto = buildDateRangeQuery(requestDto);
            
            TransactionReportResponseDto response = restClient.post()
                    .uri(REPORT_API_ENDPOINT)
                    .body(queryDto)
                    .retrieve()
                    .body(TransactionReportResponseDto.class);
            
            return response;
        } catch (Exception e) {
            logger.error("Error getting date range transaction report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get date range transaction report: " + e.getMessage(), e);
        }
    }

    // Private helper methods

    private String formatAmount(String transactionAmount) {
        return new BigDecimal(transactionAmount)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String generateQrToken(String formattedAmount) {
        try {
            return qrTokenService.generateQrToken(
                    nepalPayConfig.getMerchant().getAcquirerId(),
                    nepalPayConfig.getMerchant().getMerchantId(),
                    nepalPayConfig.getQrToken().getMerchantCategoryCode(),
                    nepalPayConfig.getQrToken().getTransactionCurrency(),
                    formattedAmount,
                    nepalPayConfig.getQrToken().getConvenienceFee(),
                    nepalPayConfig.getQrToken().getReferenceLabel());
        } catch (Exception e) {
            logger.error("Failed to generate QR token: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate QR token: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildRequestBody() {
        Map<String, Object> body = new HashMap<>();
        NepalPayConfigurationProperties.Merchant merchant = nepalPayConfig.getMerchant();

        body.put("pointOfInitialization", merchant.getPointOfInitialization());
        body.put("acquirerId", merchant.getAcquirerId());
        body.put("merchantId", merchant.getMerchantId());
        body.put("merchantName", merchant.getMerchantName());
        body.put("merchantCategoryCode", merchant.getMerchantCategoryCode());
        body.put("merchantCountry", merchant.getMerchantCountry());
        body.put("merchantCity", merchant.getMerchantCity());
        body.put("merchantPostalCode", merchant.getMerchantPostalCode());
        body.put("merchantLanguage", merchant.getMerchantLanguage());
        body.put("transactionCurrency", merchant.getTransactionCurrency());
        body.put("valueOfConvenienceFeeFixed", merchant.getConvenienceFeeFixed());
        body.put("billNumber", merchant.getBillNumber());
        body.put("referenceLabel", null);
        body.put("mobileNo", null);
        body.put("storeLabel", merchant.getStoreLabel());
        body.put("terminalLabel", merchant.getTerminalLabel());
        body.put("purposeOfTransaction", merchant.getPurposeOfTransaction());
        body.put("additionalConsumerDataRequest", null);
        body.put("loyaltyNumber", null);

        return body;
    }

    private void logRequestBody(Map<String, Object> body) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            logger.debug("Sending JSON: {}", mapper.writeValueAsString(body));
        } catch (Exception e) {
            logger.warn("Failed to log request body: {}", e.getMessage());
        }
    }

    private Map<String, Object> sendQrGenerationRequest(Map<String, Object> body) {
        Map<String, Object> responseBody = restClient.post()
                .uri(nepalPayConfig.getApi().getGenerateQrEndpoint())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (responseBody == null) {
            throw new RuntimeException("Empty response from NepalPay API");
        }

        return responseBody;
    }

    private GenerateQrResponse buildQrResponse(Map<String, Object> responseBody) {
        Map<String, String> responseData = (Map<String, String>) responseBody.get("data");

        return new GenerateQrResponse(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                (String) responseBody.get("responseCode"),
                (String) responseBody.get("responseStatus"),
                (String) responseBody.get("responseMessage"),
                responseData != null ? Map.of(
                        "qrString", responseData.get("qrString"),
                        "validationTraceId", responseData.get("validationTraceId")) : new HashMap<>());
    }

    private boolean isSuccessfulResponse(GenerateQrResponse response) {
        return "SUCCESS".equalsIgnoreCase(response.getResponseStatus());
    }

    private void saveCustomerQR(Long customerId, Map<String, String> responseData,
                               String transactionAmount, LocalDate today, String tenant) {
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
            logger.info("Successfully saved QR for customer: {}", customerId);
        } finally {
            TenantContext.clear();
        }
    }

    private SingleTransactionQueryDto buildSingleTransactionQuery(String requestId) {
        SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
        queryDto.setValidationTraceId(requestId);
        queryDto.setMerchantId("2501ELFDRY2"); // Consider moving to configuration
        queryDto.setAcquirerId("00002501"); // Consider moving to configuration
        return queryDto;
    }

    private DateRangeQueryDto buildDateRangeQuery(DateRangeTransactionRequestDto requestDto) {
        DateRangeQueryDto queryDto = new DateRangeQueryDto();
        queryDto.setFromDate(requestDto.getFromDate());
        queryDto.setToDate(requestDto.getToDate());
        queryDto.setMerchantId("2501ELFDRY2"); // Consider moving to configuration
        queryDto.setAcquirerId("00002501"); // Consider moving to configuration
        return queryDto;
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

    /**
     * Creates an error response for QR generation failures
     */
    public GenerateQrResponse createErrorResponse(String errorMessage) {
        GenerateQrResponse errorResponse = new GenerateQrResponse();
        errorResponse.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        errorResponse.setResponseStatus("ERROR");
        errorResponse.setResponseMessage("Failed to generate QR: " + errorMessage);
        return errorResponse;
    }
}