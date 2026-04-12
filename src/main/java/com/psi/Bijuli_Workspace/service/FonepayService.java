package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.psi.Bijuli_Workspace.config.FonepayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.FonepayConfigurationProperties.TenantConfig;
import com.psi.Bijuli_Workspace.config.FonepayRestClientConfig;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayGenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayQrStatusResponse;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayWebPaymentUrlResponse;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;

import jakarta.transaction.Transactional;

@Service
public class FonepayService {

    private static final Logger logger = LoggerFactory.getLogger(FonepayService.class);
    private static final String QR_DOWNLOAD_ENDPOINT = "/thirdPartyDynamicQrDownload";
    private static final String QR_STATUS_ENDPOINT = "/thirdPartyDynamicQrGetStatus";
    private static final String WEB_PAYMENT_ENDPOINT = "/api/merchantRequest";

    private final FonepayRestClientConfig restClientConfig;
    private final FonepayConfigurationProperties fonepayConfig;
    private final PaymentService paymentService;
    private final CustomerQRRepository customerQRRepository;
    private final CustomerRepository customerRepository;

    public FonepayService(FonepayRestClientConfig restClientConfig,
            FonepayConfigurationProperties fonepayConfig,
            PaymentService paymentService,
            CustomerQRRepository customerQRRepository,
            CustomerRepository customerRepository) {
        this.restClientConfig = restClientConfig;
        this.fonepayConfig = fonepayConfig;
        this.paymentService = paymentService;
        this.customerQRRepository = customerQRRepository;
        this.customerRepository = customerRepository;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Generate Dynamic QR (mirrors NepalPayService#generateQR)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Calls Fonepay's dynamic-QR download endpoint and persists an UNPAID
     * CustomerQR row.
     *
     * HMAC input: "{amount},{prn},{merchantCode},{remarks1},{remarks2}"
     */
    @Transactional
    public FonepayGenerateQrResponse generateQR(String transactionAmount, Long customerId,
            String remarks1, String remarks2, String tenant) {
        LocalDate today = LocalDate.now();

        Optional<Customer> customerOpt = customerRepository.findByCustomerNoNumeric(customerId);
        Customer customer = customerOpt
                .orElseThrow(() -> new RuntimeException("Customer not found with customer number: " + customerId));
        Long actualCustomerId = customer.getId();

        try {
            logger.info("Generating Fonepay QR for customerId: {}, amount: {}", customerId, transactionAmount);

            TenantConfig tenantConfig = fonepayConfig.getTenantConfig(tenant);
            String formattedAmount = formatAmount(transactionAmount);
            String prn = buildPrn(actualCustomerId);
            String dataValidation = hmacSha512Hex(
                    tenantConfig.getMerchant().getMerchantSecret(),
                    formattedAmount + "," + prn + ","
                            + tenantConfig.getMerchant().getMerchantCode() + ","
                            + remarks1 + "," + remarks2);

            Map<String, Object> body = buildQrRequestBody(tenantConfig, prn,
                    formattedAmount, remarks1, remarks2, dataValidation);

            Map<String, Object> responseBody = sendQrGenerationRequest(body, tenant);
            FonepayGenerateQrResponse response = buildQrResponse(prn, responseBody);

            if (isSuccessfulQrResponse(response)) {
                saveCustomerQR(actualCustomerId, prn, transactionAmount, today, CustomerQR.PaymentMethod.FONEPAY,
                        LocalDateTime.now().plusDays(3));
            }

            return response;

        } catch (Exception e) {
            logger.error("Failed to generate Fonepay QR: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate Fonepay QR: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Check QR Payment Status (mirrors
    // NepalPayService#checkPaymentStatusViaWebSocket)
    // — HTTP polling replaces WebSocket; same result: success triggers
    // handleSuccessfulTransaction
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Polls Fonepay's QR status endpoint for the given PRN.
     * On confirmed payment credits the customer account idempotently.
     *
     * HMAC input: "{prn},{merchantCode}"
     */
    public FonepayQrStatusResponse checkQrPaymentStatus(String prn, String tenant) {
        try {
            if (prn == null || prn.isBlank()) {
                throw new IllegalArgumentException("PRN cannot be null or empty");
            }

            TenantConfig tenantConfig = fonepayConfig.getTenantConfig(tenant);
            String dataValidation = hmacSha512Hex(
                    tenantConfig.getMerchant().getMerchantSecret(),
                    prn + "," + tenantConfig.getMerchant().getMerchantCode());

            Map<String, Object> body = new HashMap<>();
            body.put("prn", prn);
            body.put("merchantCode", tenantConfig.getMerchant().getMerchantCode());
            body.put("dataValidation", dataValidation);
            body.put("username", tenantConfig.getAuth().getUsername());
            body.put("password", tenantConfig.getAuth().getPassword());

            @SuppressWarnings("unchecked")
            Map<String, Object> responseBody = restClientConfig.qrRestClientForTenant(tenant).post()
                    .uri(QR_STATUS_ENDPOINT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (responseBody == null) {
                throw new RuntimeException("Empty response from Fonepay QR status API");
            }

            FonepayQrStatusResponse response = buildQrStatusResponse(prn, responseBody);

            if ("PAID".equalsIgnoreCase(response.getPaymentStatus())) {
                handleSuccessfulTransaction(prn);
            }

            return response;

        } catch (Exception e) {
            logger.error("Fonepay QR status check failed for PRN {}: {}", prn, e.getMessage(), e);
            throw new RuntimeException("Failed to check Fonepay QR payment status: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Generate Web Payment URL (mirrors
    // NepalPayService#getSingleTransactionReport)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds a Fonepay web-payment redirect URL signed with HMAC-SHA512.
     *
     * HMAC input: "{PID},{MD},{PRN},{AMT},{CRN},{DT},{R1},{R2},{RU}"
     */
    public FonepayWebPaymentUrlResponse generateWebPaymentUrl(String transactionAmount, Long customerId,
            String remarks1, String remarks2,
            String tenant) {
        try {
            if (transactionAmount == null || transactionAmount.isBlank()) {
                throw new IllegalArgumentException("Transaction amount cannot be null or empty");
            }

            TenantConfig tenantConfig = fonepayConfig.getTenantConfig(tenant);
            String formattedAmount = formatAmount(transactionAmount);
            String prn = buildPrn(customerId);
            String date = buildDate();
            String returnUrl = tenantConfig.getMerchant().getReturnUrl();

            String concatenated = String.join(",",
                    tenantConfig.getMerchant().getMerchantCode(), "P",
                    prn, formattedAmount,
                    tenantConfig.getMerchant().getCurrency(),
                    date, remarks1, remarks2, returnUrl);

            String dv = hmacSha512Hex(tenantConfig.getMerchant().getMerchantSecret(), concatenated);

            String paymentUrl = buildWebPaymentUrl(tenantConfig, prn, formattedAmount,
                    date, remarks1, remarks2, returnUrl, dv);

            if (paymentUrl == null) {
                throw new RuntimeException("Failed to build Fonepay payment URL");
            }

            logger.info("Generated Fonepay web payment URL for customer {}, PRN={}", customerId, prn);

            return new FonepayWebPaymentUrlResponse(
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    prn, paymentUrl, "SUCCESS", null);

        } catch (Exception e) {
            logger.error("Failed to generate Fonepay web payment URL for customer {}: {}",
                    customerId, e.getMessage(), e);
            throw new RuntimeException("Failed to generate Fonepay web payment URL: " + e.getMessage(), e);
        }
    }

    /**
     * Validates the DV parameter Fonepay sends back on the return URL.
     * Re-computes HMAC-SHA512 and compares; on success credits the customer.
     *
     * HMAC input: "{PID},{MD},{PRN},{AMT},{CRN},{UID},{BC},{INI},{P_APV},{P_TYPE}"
     */
    public boolean verifyWebPaymentCallback(String pid, String prn, String amt,
            String uid, String bc, String ini,
            String p_apv, String p_type,
            String dv, String tenant) {
        try {
            TenantConfig tenantConfig = fonepayConfig.getTenantConfig(tenant);
            String concatenated = String.join(",", pid, "P", prn, amt, "NPR",
                    uid, bc, ini, p_apv, p_type);
            String expected = hmacSha512Hex(tenantConfig.getMerchant().getMerchantSecret(), concatenated);
            boolean valid = expected.equalsIgnoreCase(dv);
            if (valid) {
                handleSuccessfulTransaction(prn);
            }
            return valid;
        } catch (Exception e) {
            logger.error("Fonepay callback verification failed for PRN {}: {}", prn, e.getMessage(), e);
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    private String formatAmount(String transactionAmount) {
        return new BigDecimal(transactionAmount)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String buildPrn(Long customerId) {
        return "FP_" + customerId + "_" + UUID.randomUUID().toString().replace("-", "");
    }

    private String buildDate() {
        LocalDate today = LocalDate.now();
        return String.format("%02d/%02d/%04d",
                today.getMonthValue(), today.getDayOfMonth(), today.getYear());
    }

    private Map<String, Object> buildQrRequestBody(TenantConfig tenantConfig, String prn,
            String amount, String remarks1,
            String remarks2, String dataValidation) {
        Map<String, Object> body = new HashMap<>();
        body.put("amount", Double.parseDouble(amount));
        body.put("remarks1", remarks1);
        body.put("remarks2", remarks2);
        body.put("prn", prn);
        body.put("merchantCode", tenantConfig.getMerchant().getMerchantCode());
        body.put("dataValidation", dataValidation);
        body.put("username", tenantConfig.getAuth().getUsername());
        body.put("password", tenantConfig.getAuth().getPassword());
        return body;
    }

    private Map<String, Object> sendQrGenerationRequest(Map<String, Object> body, String tenant) {
        @SuppressWarnings("unchecked")
        Map<String, Object> responseBody = restClientConfig.qrRestClientForTenant(tenant).post()
                .uri(QR_DOWNLOAD_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (responseBody == null) {
            throw new RuntimeException("Empty response from Fonepay QR API");
        }
        return responseBody;
    }

    private FonepayGenerateQrResponse buildQrResponse(String prn, Map<String, Object> responseBody) {
        boolean success = Boolean.TRUE.equals(responseBody.get("success"))
                || "SUCCESS".equalsIgnoreCase(String.valueOf(responseBody.get("status")));

        return new FonepayGenerateQrResponse(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                prn,
                success ? "SUCCESS" : "FAILED",
                String.valueOf(responseBody.getOrDefault("message", "")),
                String.valueOf(responseBody.getOrDefault("qrMessage", "")),
                responseBody);
    }

    private FonepayQrStatusResponse buildQrStatusResponse(String prn, Map<String, Object> responseBody) {
        Object status = responseBody.get("paymentStatus");
        boolean paid = status != null
                && ("COMPLETE".equalsIgnoreCase(String.valueOf(status))
                        || "SUCCESS".equalsIgnoreCase(String.valueOf(status)));

        return new FonepayQrStatusResponse(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                prn,
                paid ? "PAID" : "PENDING",
                responseBody);
    }

    private boolean isSuccessfulQrResponse(FonepayGenerateQrResponse response) {
        return "SUCCESS".equalsIgnoreCase(response.getStatus());
    }

    private void saveCustomerQR(Long customerId, String prn,
            String transactionAmount, LocalDate today, CustomerQR.PaymentMethod paymentMethod,
            LocalDateTime expiresAt) {
        CustomerQR newQR = new CustomerQR();
        newQR.setCustomerId(customerId);
        newQR.setValidationTraceId(prn); // PRN stored in same validationTraceId column
        newQR.setAmount(new BigDecimal(transactionAmount).intValue());
        newQR.setCreatedDate(today);
        newQR.setPaymentMethod(paymentMethod);
        newQR.setExpiresAt(expiresAt);
        newQR.setStatus(CustomerQR.QRStatus.UNPAID);
        customerQRRepository.save(newQR);
        logger.info("Successfully saved Fonepay QR for customer: {}, PRN={}", customerId, prn);
    }

    private void handleSuccessfulTransaction(String prn) throws JsonProcessingException {
        CustomerQR customerQR = customerQRRepository
                .findByValidationTraceId(prn)
                .orElseThrow(() -> new RuntimeException("No QR found with PRN: " + prn));

        // Fast exit if already fully processed
        if (customerQR.getStatus() == CustomerQR.QRStatus.PAID) {
            return;
        }

        // Deterministic idempotency key
        String idempotencyKey = "FONEPAY-" + prn;

        // FIRST: credit money (idempotent & safe)
        paymentService.processPaymentIdempotent(
                idempotencyKey,
                "/fonepay/confirm/" + prn,
                customerQR.getCustomerId(),
                BigDecimal.valueOf(customerQR.getAmount()),
                "ONLINE",
                "FONEPAY");

        // THEN: mark QR as PAID
        customerQR.setStatus(CustomerQR.QRStatus.PAID);
        customerQRRepository.save(customerQR);
    }

    private String buildWebPaymentUrl(TenantConfig cfg, String prn, String amt,
            String date, String r1, String r2,
            String returnUrl, String dv) {
        String base = fonepayConfig.getApi().getBaseUrl() + WEB_PAYMENT_ENDPOINT;
        return base
                + "?PID=" + cfg.getMerchant().getMerchantCode()
                + "&MD=P"
                + "&PRN=" + prn
                + "&AMT=" + amt
                + "&CRN=" + cfg.getMerchant().getCurrency()
                + "&DT=" + encode(date)
                + "&R1=" + encode(r1)
                + "&R2=" + encode(r2)
                + "&DV=" + dv
                + "&RU=" + encode(returnUrl);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Error response helper (mirrors NepalPayService#createErrorResponse)
    // ─────────────────────────────────────────────────────────────────────────

    public FonepayGenerateQrResponse createErrorResponse(String errorMessage) {
        FonepayGenerateQrResponse errorResponse = new FonepayGenerateQrResponse();
        errorResponse.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        errorResponse.setStatus("ERROR");
        errorResponse.setMessage("Failed to generate Fonepay QR: " + errorMessage);
        return errorResponse;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Crypto — javax.crypto only, no extra dependency
    // ─────────────────────────────────────────────────────────────────────────

    private String hmacSha512Hex(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(raw.length * 2);
            for (byte b : raw) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA512 computation failed", e);
        }
    }

    private String encode(String value) {
        try {
            return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return value;
        }
    }
}
