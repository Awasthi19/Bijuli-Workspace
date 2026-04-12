package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties.TenantConfig;
import com.psi.Bijuli_Workspace.config.RestClientConfig;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.DateRangeTransactionRequestDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.GenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.utils.NepalPayWebSocketClient;

import jakarta.transaction.Transactional;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

@Service
public class NepalPayService {

    private static final Logger logger = LoggerFactory.getLogger(NepalPayService.class);
    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";

    private final RestClientConfig restClientConfig;

    private final CustomerQRRepository customerQRRepository;
    private final NepalPayConfigurationProperties nepalPayConfig;
    private final QrTokenService qrTokenService;
    private final PaymentService paymentService;
    private final CustomerRepository customerRepository;

    public NepalPayService(RestClientConfig restClientConfig,
            CustomerQRRepository customerQRRepository,
            NepalPayConfigurationProperties nepalPayConfig,
            QrTokenService qrTokenService,
            PaymentService paymentService,
            CustomerRepository customerRepository) {
        this.restClientConfig = restClientConfig;
        this.customerQRRepository = customerQRRepository;
        this.nepalPayConfig = nepalPayConfig;
        this.qrTokenService = qrTokenService;
        this.paymentService = paymentService;
        this.customerRepository = customerRepository;
    }

    /**
     * Generates a QR code for payment
     */
    @Transactional
    public GenerateQrResponse generateQR(String transactionAmount, Long customerId, String tenant) {
        LocalDate today = LocalDate.now();

        Optional<Customer> customerOpt = customerRepository.findByCustomerNoNumeric(customerId);

        Customer customer = customerOpt
                .orElseThrow(() -> new RuntimeException("Customer not found with customer number: " + customerId));

        Long actualCustomerId = customer.getId();

        try {
            logger.info("Generating new QR for customerId: {}, transactionAmount: {}", customerId, transactionAmount);

            Map<String, Object> body = buildRequestBody(tenant);
            String formattedAmount = formatAmount(transactionAmount);
            body.put("transactionAmount", formattedAmount);

            String token = generateQrToken(formattedAmount, tenant);
            body.put("token", token);

            Map<String, Object> responseBody = sendQrGenerationRequest(body, tenant);
            GenerateQrResponse response = buildQrResponse(responseBody);

            // Save to DB if successful
            if (isSuccessfulResponse(response)) {
                Map<String, String> responseData = (Map<String, String>) responseBody.get("data");
                saveCustomerQR(actualCustomerId, responseData, transactionAmount, today,
                        CustomerQR.PaymentMethod.NEPALPAY,
                        LocalDateTime.now().plusDays(3));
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

            TenantConfig tenantConfig = nepalPayConfig.getTenantConfig(tenant);

            NepalPayWebSocketClient client = new NepalPayWebSocketClient(
                    latch, response, error, requestId, tenantConfig);

            URI serverEndpointURI = new URI("wss://ws.nepalpay.com.np/nqrws");
            Session session = container.connectToServer(client, serverEndpointURI);

            // Wait for up to 3 minutes to receive the expected status
            boolean responseReceived = latch.await(Long.parseLong(tenantConfig.getWebSocket().getConnectionTimeout()),
                    TimeUnit.MINUTES);

            if (session.isOpen()) {
                System.out.println("Closing WebSocket session...");
                session.close();
            }

            if (!responseReceived) {
                throw new RuntimeException(
                        "Timeout waiting for expected status (ENTR, PARSED, COMPLETED, or FAILED)");
            }

            if (error.get() != null) {
                throw new RuntimeException("WebSocket error: " + error.get());
            }

            JsonNode jsonResponse = response.get();

            if (jsonResponse == null) {
                throw new RuntimeException("No valid response received");
            }

            if ("COMPLETED".equalsIgnoreCase(jsonResponse.get("status").asText())) {
                handleSuccessfulTransaction(requestId);
            }

            return jsonResponse;

        } catch (Exception e) {
            logger.error("WebSocket status check failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to check payment status: " + e.getMessage(), e);
        }
    }

    /**
     * Gets single transaction report
     */
    public TransactionReportResponseDto getSingleTransactionReport(
            String requestId,
            String tenant) {
        try {
            if (requestId == null || requestId.isBlank()) {
                throw new IllegalArgumentException("RequestId cannot be null or empty");
            }

            SingleTransactionQueryDto queryDto = buildSingleTransactionQuery(requestId, tenant);

            TransactionReportResponseDto response = restClientConfig.restClientForTenant(tenant).post()
                    .uri(REPORT_API_ENDPOINT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(queryDto)
                    .retrieve()
                    .body(TransactionReportResponseDto.class);

            if (response == null) {
                throw new RuntimeException("Empty response from NepalPay transaction report API");
            }

            // Centralized success handling
            if ("SUCCESS".equalsIgnoreCase(response.getResponseStatus())) {
                handleSuccessfulTransaction(requestId);
            }

            return response;

        } catch (Exception e) {
            logger.error("Failed to get single transaction report for requestId {}: {}",
                    requestId, e.getMessage(), e);
            throw new RuntimeException("Failed to get transaction report: " + e.getMessage(), e);
        }
    }

    /**
     * Gets transaction report for a date range
     */
    public TransactionReportResponseDto getDateRangeTransactionReport(DateRangeTransactionRequestDto requestDto,
            String tenant) {
        try {
            DateRangeQueryDto queryDto = buildDateRangeQuery(requestDto, tenant);

            TransactionReportResponseDto response = restClientConfig.restClientForTenant(tenant).post()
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

    private String generateQrToken(String formattedAmount, String tenant) {
        try {
            NepalPayConfigurationProperties.TenantConfig tenantConfig = nepalPayConfig.getTenantConfig(tenant);

            NepalPayConfigurationProperties.QrToken qrToken = tenantConfig.getQrToken();

            return qrTokenService.generateQrToken(
                    tenant,
                    tenantConfig.getMerchant().getAcquirerId(),
                    tenantConfig.getMerchant().getMerchantId(),
                    qrToken.getMerchantCategoryCode(),
                    qrToken.getTransactionCurrency(),
                    formattedAmount,
                    tenantConfig.getMerchant().getBillNumber(),
                    qrToken.getUserName());
        } catch (Exception e) {
            logger.error(
                    "Failed to generate QR token for tenant {}: {}",
                    tenant,
                    e.getMessage(),
                    e);
            throw new RuntimeException(
                    "Failed to generate QR token: " + e.getMessage(),
                    e);
        }
    }

    private Map<String, Object> buildRequestBody(String tenant) {
        Map<String, Object> body = new HashMap<>();
        NepalPayConfigurationProperties.TenantConfig tenantConfig = nepalPayConfig.getTenantConfig(tenant);
        NepalPayConfigurationProperties.Merchant merchant = tenantConfig.getMerchant();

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

    private Map<String, Object> sendQrGenerationRequest(Map<String, Object> body, String tenant) {
        String endpoint = nepalPayConfig.getApi().getGenerateQrEndpoint();
        if (endpoint == null) {
            throw new IllegalStateException("Generate QR endpoint is not configured");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> responseBody = restClientConfig.restClientForTenant(tenant).post()
                .uri(endpoint)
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
            String transactionAmount, LocalDate today, CustomerQR.PaymentMethod paymentMethod,
            LocalDateTime expiresAt) {

        CustomerQR newQR = new CustomerQR();
        newQR.setCustomerId(customerId);
        newQR.setValidationTraceId(responseData.get("validationTraceId"));
        newQR.setAmount(new BigDecimal(transactionAmount).intValue());
        newQR.setCreatedDate(today);
        newQR.setStatus(CustomerQR.QRStatus.UNPAID);
        newQR.setPaymentMethod(paymentMethod);
        newQR.setExpiresAt(expiresAt);

        customerQRRepository.save(newQR);
        logger.info("Successfully saved QR for customer: {}", customerId);

    }

    private SingleTransactionQueryDto buildSingleTransactionQuery(String requestId, String tenant) {
        NepalPayConfigurationProperties.TenantConfig tenantConfig = nepalPayConfig.getTenantConfig(tenant);

        SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
        queryDto.setValidationTraceId(requestId);
        queryDto.setMerchantId(tenantConfig.getMerchant().getMerchantId());
        queryDto.setAcquirerId(tenantConfig.getMerchant().getAcquirerId());
        return queryDto;
    }

    private DateRangeQueryDto buildDateRangeQuery(
            DateRangeTransactionRequestDto requestDto,
            String tenant) {
        NepalPayConfigurationProperties.TenantConfig tenantConfig = nepalPayConfig.getTenantConfig(tenant);

        DateRangeQueryDto queryDto = new DateRangeQueryDto();
        queryDto.setFromDate(requestDto.getFromDate());
        queryDto.setToDate(requestDto.getToDate());
        queryDto.setMerchantId(tenantConfig.getMerchant().getMerchantId());
        queryDto.setAcquirerId(tenantConfig.getMerchant().getAcquirerId());

        return queryDto;
    }

    private void handleSuccessfulTransaction(String validationTraceId) throws JsonProcessingException {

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