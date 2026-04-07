package com.psi.Bijuli_Workspace.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePaymentForKhalti;
import com.psi.Bijuli_Workspace.dto.WalletPaymentRequest;
import com.psi.Bijuli_Workspace.response.ApiResponse;
import com.psi.Bijuli_Workspace.service.OnlinePaymentService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/online-payment")
public class OnlinePaymentController {

    // =====================================================
    // DEPENDENCIES
    // =====================================================

    @Autowired
    private OnlinePaymentService onlinePaymentService;

    @Value("${online.payment.api.key}")
    private String expectedApiKey;

    // =====================================================
    // LOOKUP
    // =====================================================

    @GetMapping("/customer/lookup")
    public ResponseEntity<ApiResponse<?>> lookupCustomer(
            @RequestParam Long customerId,
            @RequestParam String tenant,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey) {

        if (isApiKeyInvalid(apiKey)) {
            return unauthorizedResponse();
        }

        if (customerId == null || tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "ERROR", null, "customerId and tenant are required"));
        }

        try {
            TenantContext.setTenant(tenant);

            OnlinePaymentService.CustomerLookupDTO customer = onlinePaymentService.lookupCustomer(customerId, tenant);

            return ResponseEntity.ok(
                    new ApiResponse<>(200, "SUCCESS", customer, null));

        } catch (OnlinePaymentService.CustomerNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "ERROR", null, e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "ERROR", null, "An unexpected error occurred"));

        } finally {
            TenantContext.clear();
        }
    }

    // =====================================================
    // RECEIPT
    // =====================================================

    @GetMapping("/receipt")
    public ResponseEntity<ApiResponse<?>> getReceipt(
            @RequestParam String receiptName,
            @RequestParam String tenant,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey) {

        if (isApiKeyInvalid(apiKey)) {
            return unauthorizedResponse();
        }

        if (receiptName == null || receiptName.isEmpty() || tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "ERROR", null, "receiptName and tenant are required"));
        }

        try {
            TenantContext.setTenant(tenant);

            PaidBillDTO receipt = onlinePaymentService.getReceiptByReceiptName(receiptName, tenant);

            return ResponseEntity.ok(
                    new ApiResponse<>(200, "SUCCESS", receipt, null));

        } catch (OnlinePaymentService.ReceiptNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "ERROR", null, e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "ERROR", null, "An unexpected error occurred"));

        } finally {
            TenantContext.clear();
        }
    }

    // =====================================================
    // SHARED HELPERS
    // =====================================================

    private ResponseEntity<ApiResponse<?>> unauthorizedResponse() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>(401, "ERROR", null, "Missing or invalid API key"));
    }

    private boolean isApiKeyInvalid(String apiKey) {
        return apiKey == null || !apiKey.equals(expectedApiKey);
    }

    // =====================================================
    // KHALTI
    // =====================================================

    @GetMapping("/khalti/topay")
    public ResponseEntity<ApiResponse<?>> getPaymentDetailsForKhalti(
            @RequestParam Long customerId,
            @RequestParam String tenant,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey) {

        if (isApiKeyInvalid(apiKey)) {
            return unauthorizedResponse();
        }

        if (customerId == null || tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "ERROR", null, "customerId and tenant are required"));
        }

        try {
            TenantContext.setTenant(tenant);

            PaymentDetailsForOnlinePaymentForKhalti paymentDetail = onlinePaymentService
                    .getPaymentDetailsForKhalti(customerId, tenant);

            return ResponseEntity.ok(
                    new ApiResponse<>(200, "SUCCESS", paymentDetail, null));

        } catch (OnlinePaymentService.CustomerNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "ERROR", null, e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "ERROR", null, "An unexpected error occurred"));

        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/khalti/pay")
    public ResponseEntity<ApiResponse<?>> processKhaltiPayment(
            @RequestBody WalletPaymentRequest paymentRequest,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey) {

        if (isApiKeyInvalid(apiKey)) {
            return unauthorizedResponse();
        }

        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "ERROR", null, "X-Idempotency-Key header is required"));
        }

        if (paymentRequest == null ||
                paymentRequest.getCustomerId() == null ||
                paymentRequest.getAmount() == null ||
                paymentRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0 ||
                paymentRequest.getTenant() == null ||
                paymentRequest.getTenant().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "ERROR", null,
                            "customerId, amount (> 0), and tenant are required"));
        }

        try {
            TenantContext.setTenant(paymentRequest.getTenant());

            PaidBillDTO bill = onlinePaymentService.processKhaltiPayment(
                    idempotencyKey,
                    paymentRequest.getCustomerId(),
                    paymentRequest.getAmount());

            ActivityLogger.log(
                    "KHALTI",
                    paymentRequest.getCustomerId(),
                    "Online Payment (Khalti)",
                    paymentRequest.getAmount().toString());

            return ResponseEntity.ok(
                    new ApiResponse<>(200, "SUCCESS", bill, null));

        } catch (OnlinePaymentService.CustomerNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "ERROR", null, e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(409, "ERROR", null, "Payment already in progress"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "ERROR", null, "Payment processing failed"));

        } finally {
            TenantContext.clear();
        }
    }

    @GetMapping("/khalti/status")
    public ResponseEntity<ApiResponse<?>> getKhaltiPaymentStatus(
            @RequestParam String idempotencyKey,
            @RequestParam String tenant,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey) {

        if (isApiKeyInvalid(apiKey))
            return unauthorizedResponse();

        if (idempotencyKey == null || idempotencyKey.isEmpty() || tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(400, "ERROR", null, "idempotencyKey and tenant are required"));
        }

        try {
            TenantContext.setTenant(tenant);

            PaidBillDTO bill = onlinePaymentService.getPaymentStatusByIdempotencyKey(idempotencyKey);

            return ResponseEntity.ok(new ApiResponse<>(200, "SUCCESS", bill, null));

        } catch (OnlinePaymentService.ReceiptNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(404, "ERROR", null, e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(409, "ERROR", null, "Payment is still in progress, retry shortly"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "ERROR", null, "An unexpected error occurred"));

        } finally {
            TenantContext.clear();
        }
    }

    // =====================================================
    // Add similar endpoints for other payment gateways following the same pattern
    // =====================================================

}