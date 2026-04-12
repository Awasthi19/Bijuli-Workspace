package com.psi.Bijuli_Workspace.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.psi.Bijuli_Workspace.dto.fonepay.FonepayGenerateQrRequest;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayGenerateQrResponse;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayQrStatusResponse;
import com.psi.Bijuli_Workspace.dto.fonepay.FonepayWebPaymentUrlResponse;
import com.psi.Bijuli_Workspace.service.FonepayService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/onlinepay/fonepay")
public class FonepayController {

    private static final Logger logger = LoggerFactory.getLogger(FonepayController.class);

    private final FonepayService fonepayService;

    public FonepayController(FonepayService fonepayService) {
        this.fonepayService = fonepayService;
    }

    // ─────────────────────────────────────────────
    // 1. Generate Dynamic QR
    // ─────────────────────────────────────────────
    @PostMapping("/generate-qr")
    public ResponseEntity<FonepayGenerateQrResponse> generateQR(
            @RequestBody FonepayGenerateQrRequest request) {

        try {
            TenantContext.setTenant(request.getTenant());

            FonepayGenerateQrResponse response = fonepayService.generateQR(
                    request.getTransactionAmount(),
                    request.getCustomerId(),
                    request.getRemarks1(),
                    request.getRemarks2(),
                    request.getTenant());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(fonepayService.createErrorResponse(e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(fonepayService.createErrorResponse(e.getMessage()));

        } finally {
            TenantContext.clear();
        }
    }

    // ─────────────────────────────────────────────
    // 2. Check QR Status
    // ─────────────────────────────────────────────
    @PostMapping("/check-status")
    public ResponseEntity<?> checkQrStatus(
            @RequestParam String prn,
            @RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);

            FonepayQrStatusResponse response = fonepayService.checkQrPaymentStatus(prn, tenant);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            logger.error("Status check failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));

        } finally {
            TenantContext.clear();
        }
    }

    // ─────────────────────────────────────────────
    // 3. Generate Web Payment URL
    // ─────────────────────────────────────────────
    @PostMapping("/generate-web-url")
    public ResponseEntity<FonepayWebPaymentUrlResponse> generateWebPaymentUrl(
            @RequestParam String transactionAmount,
            @RequestParam Long customerId,
            @RequestParam(defaultValue = "") String remarks1,
            @RequestParam(defaultValue = "") String remarks2,
            @RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);

            FonepayWebPaymentUrlResponse response = fonepayService.generateWebPaymentUrl(transactionAmount, customerId,
                    remarks1, remarks2, tenant);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Web payment URL generation failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new FonepayWebPaymentUrlResponse(
                            null, null, null, "ERROR", e.getMessage()));

        } finally {
            TenantContext.clear();
        }
    }

    // ─────────────────────────────────────────────
    // 4. Verify Callback (Fonepay Return URL)
    // ─────────────────────────────────────────────
    @PostMapping("/verify-callback")
    public ResponseEntity<?> verifyCallback(
            @RequestParam String PID,
            @RequestParam String PRN,
            @RequestParam String AMT,
            @RequestParam String UID,
            @RequestParam String BC,
            @RequestParam String INI,
            @RequestParam String P_APV,
            @RequestParam String P_TYPE,
            @RequestParam String DV,
            @RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);

            boolean isValid = fonepayService.verifyWebPaymentCallback(
                    PID, PRN, AMT, UID, BC, INI, P_APV, P_TYPE, DV, tenant);

            if (isValid) {
                return ResponseEntity.ok(Map.of("status", "VERIFIED"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "INVALID_SIGNATURE"));
            }

        } catch (Exception e) {
            logger.error("Callback verification failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));

        } finally {
            TenantContext.clear();
        }
    }
}