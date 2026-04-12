package com.psi.Bijuli_Workspace.utils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.psi.Bijuli_Workspace.config.FonepayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.FonepayConfigurationProperties.TenantConfig;
import com.psi.Bijuli_Workspace.config.FonepayRestClientConfig;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayQrStatusResponse;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;

public class FonepayCallbackUtil {

    private static final Logger logger = LoggerFactory.getLogger(FonepayCallbackUtil.class);
    private static final String QR_STATUS_ENDPOINT = "/thirdPartyDynamicQrGetStatus";

    private FonepayCallbackUtil() {
        // Prevent instantiation
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Check QR Payment Status (called by PaymentService directly)
    // ─────────────────────────────────────────────────────────────────────────

    public static FonepayQrStatusResponse checkQrPaymentStatus(
            String prn,
            String tenant,
            FonepayRestClientConfig restClientConfig,
            FonepayConfigurationProperties fonepayConfig,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) throws JsonProcessingException {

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
            handleSuccessfulTransaction(prn, customerQRRepository, paymentService);
        }

        return response;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Verify Web Payment Callback (called by FonepayService)
    // ─────────────────────────────────────────────────────────────────────────

    public static boolean verifyWebPaymentCallback(
            String pid, String prn, String amt,
            String uid, String bc, String ini,
            String p_apv, String p_type,
            String dv, String tenant,
            FonepayConfigurationProperties fonepayConfig,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) {

        try {
            TenantConfig tenantConfig = fonepayConfig.getTenantConfig(tenant);
            String concatenated = String.join(",", pid, "P", prn, amt, "NPR",
                    uid, bc, ini, p_apv, p_type);
            String expected = hmacSha512Hex(
                    tenantConfig.getMerchant().getMerchantSecret(), concatenated);

            boolean valid = expected.equalsIgnoreCase(dv);

            if (valid) {
                handleSuccessfulTransaction(prn, customerQRRepository, paymentService);
            }

            return valid;

        } catch (Exception e) {
            logger.error("Fonepay callback verification failed for PRN {}: {}", prn, e.getMessage(), e);
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Shared: handle confirmed payment (idempotent)
    // ─────────────────────────────────────────────────────────────────────────

    private static void handleSuccessfulTransaction(
            String prn,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) throws JsonProcessingException {

        CustomerQR customerQR = customerQRRepository
                .findByValidationTraceId(prn)
                .orElseThrow(() -> new RuntimeException("No QR found with PRN: " + prn));

        // Fast exit if already processed
        if (customerQR.getStatus() == CustomerQR.QRStatus.PAID) {
            logger.info("QR already processed for PRN: {}", prn);
            return;
        }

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

        logger.info("Successfully processed Fonepay payment for PRN: {}", prn);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Shared: build status response
    // ─────────────────────────────────────────────────────────────────────────

    private static FonepayQrStatusResponse buildQrStatusResponse(
            String prn, Map<String, Object> responseBody) {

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

    // ─────────────────────────────────────────────────────────────────────────
    // Crypto
    // ─────────────────────────────────────────────────────────────────────────

    public static String hmacSha512Hex(String secret, String data) {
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
}
