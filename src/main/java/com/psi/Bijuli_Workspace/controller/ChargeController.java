package com.psi.Bijuli_Workspace.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePayment;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePaymentForKhalti;
import com.psi.Bijuli_Workspace.dto.TaxInvoiceDTO;
import com.psi.Bijuli_Workspace.dto.WalletPaymentRequest;
import com.psi.Bijuli_Workspace.customerportal.CustomerPrincipal;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;
import com.psi.Bijuli_Workspace.service.ChargeService;
import com.psi.Bijuli_Workspace.service.CancellationService.ActiveDiscountAllocationException;
import com.psi.Bijuli_Workspace.service.PaymentService;
import com.psi.Bijuli_Workspace.service.TaxInvoiceService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/charges")
public class ChargeController {

    @Autowired
    private ChargeService chargeService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ReceiptNumberRepository receiptNumberRepository;

    @Autowired
    private TaxInvoiceService taxInvoiceService;

    @PostMapping("/administrative")
    public ResponseEntity<String> createAdministrativeCharge(@RequestBody AdministrativeChargeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        System.out.println("Authenticated user: " + username);
        try {
            chargeService.createAdministrativeCharge(dto, username);
            ActivityLogger.log(
                    username,
                    dto.getCustomerId(),
                    dto.getDescription(),
                    dto.getAmount().toString());
            return ResponseEntity.ok("Administrative charge created and ledger updated");
        } catch (Exception e) {
            ActivityLogger.log(
                    username,
                    dto.getCustomerId(),
                    "Failed to create charge: " + e.getMessage(),
                    dto.getAmount().toString());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create administrative charge: " + e.getMessage());
        }
    }

    @PostMapping("/administrative/batch")
    public ResponseEntity<String> createBatchAdministrativeCharges(
            @RequestParam Long customerId,
            @RequestBody List<AdministrativeChargeDTO> charges) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        List<Long> createdIds = chargeService.createBatchAdministrativeCharges(customerId, charges, username);
        ActivityLogger.log(
                username,
                customerId,
                "BATCH_ADMINISTRATIVE_CHARGES_CREATED",
                createdIds.toString());
        return ResponseEntity.ok("Created " + createdIds.size() + " administrative charges and updated ledger");
    }

    @PostMapping("/meter-reading")
    public ResponseEntity<String> createMeterReadingCharge(@RequestBody MeterReadingChargeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        chargeService.createMeterReadingCharge(dto);
        ActivityLogger.log(
                username,
                dto.getCustomerId(),
                "Reading ",
                String.valueOf(dto.getReading()));
        return ResponseEntity.ok("Meter reading charge created and ledger updated");
    }

    @PostMapping("/meter-reading/batch/{tenantId}")
    public ResponseEntity<String> createBatchMeterReadingCharges(
            @RequestBody List<MeterReadingChargeDTO> charges,
            @PathVariable String tenantId) {
        try {
            TenantContext.setTenant(tenantId); // Set the tenant here
            String res = chargeService.createBatchMeterReadingCharges(charges);
            ActivityLogger.log(
                    null,
                    null,
                    "POS meter reading upload",
                    String.valueOf(charges.size()));
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        } finally {
            TenantContext.clear(); // Clear it in finally
        }
    }

    @GetMapping("/topay")
    public ResponseEntity<PaymentDetailDTO> getChargesToPay(@RequestParam Long customerId) {
        PaymentDetailDTO paymentDetail = paymentService.getPaymentDetails(customerId);
        return ResponseEntity.ok(paymentDetail);
    }

    @GetMapping("/topay-online")
    public ResponseEntity<PaymentDetailsForOnlinePayment> getOnlinePaymentDetails(@RequestParam Long customerId,
            @RequestParam String tenant) {
        // check if customerId and tenant is null or empty
        if (customerId == null || tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest().body(null);
        }

        try {
            // Set the tenant context
            TenantContext.setTenant(tenant);

            PaymentDetailsForOnlinePayment paymentDetail = paymentService.getPaymentDetailsForOnlinePayment(customerId,
                    tenant);
            return ResponseEntity.ok(paymentDetail);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        } finally {
            TenantContext.clear(); // Clear it in finally
        }
    }

    @GetMapping("/topay-online/khalti")
    public ResponseEntity<PaymentDetailsForOnlinePaymentForKhalti> getOnlinePaymentDetailsForKhalti(
            @RequestParam Long customerId,
            @RequestParam String tenant) {

        if (customerId == null || tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest().body(null);
        }

        try {
            TenantContext.setTenant(tenant);

            PaymentDetailsForOnlinePaymentForKhalti paymentDetail = paymentService
                    .getPaymentDetailsForOnlinePaymentForKhalti(
                            customerId,
                            tenant);
            return ResponseEntity.ok(paymentDetail);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/pay-online/khalti")
    public ResponseEntity<?> processWalletPayment(
            @RequestBody WalletPaymentRequest paymentRequest,
            @RequestHeader("X-Idempotency-Key") String idempotencyKey) {

        if (paymentRequest == null ||
                paymentRequest.getCustomerId() == null ||
                paymentRequest.getAmount() == null ||
                paymentRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0 ||
                paymentRequest.getTenant() == null ||
                paymentRequest.getTenant().isEmpty()) {

            return ResponseEntity.badRequest().body("Invalid input.");
        }

        try {
            TenantContext.setTenant(paymentRequest.getTenant());

            PaidBillDTO bill = paymentService.processPaymentIdempotent(
                    idempotencyKey,
                    "/api/charges/pay-online/khalti",
                    paymentRequest.getCustomerId(),
                    paymentRequest.getAmount(),
                    "KHALTI",
                    "WALLET");

            ActivityLogger.log(
                    "KHALTI",
                    paymentRequest.getCustomerId(),
                    "Online Payment (Khalti)",
                    paymentRequest.getAmount().toString());

            return ResponseEntity.ok(bill);

        } catch (ActiveDiscountAllocationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Payment already in progress");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Payment processing failed: " + e.getMessage());

        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/pay")
    public ResponseEntity<?> processPayment(
            @RequestParam Long customerId,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMethod,
            @RequestHeader("X-Idempotency-Key") String idempotencyKey) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication != null ? authentication.getName() : "system";

        try {
            PaidBillDTO result = paymentService.processPaymentIdempotent(
                    idempotencyKey,
                    "/api/charges/pay",
                    customerId,
                    amount,
                    username,
                    paymentMethod);

            ActivityLogger.log(username, customerId, "Payment processed", amount.toString());

            return ResponseEntity.ok(result);

        } catch (IllegalStateException e) {
            // Payment already in progress
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Payment already in progress");

        } catch (Exception e) {
            ActivityLogger.log(username, customerId,
                    "Payment failed: " + e.getMessage(), amount.toString());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Payment failed: " + e.getMessage());
        }
    }

    @GetMapping("/bill")
    public ResponseEntity<PaidBillDTO> getBillByReceiptNumber(
            @RequestParam(required = false) Long customerId,
            @RequestParam Long receiptId,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomerPrincipal customer) {
            customerId = customer.customerId();
            if (receiptNumberRepository.findById(receiptId)
                    .filter(receipt -> !receipt.isCancelled()).isEmpty()) {
                return ResponseEntity.notFound().build();
            }
        } else if (customerId == null) {
            return ResponseEntity.badRequest().build();
        }
        PaidBillDTO bill = paymentService.getPaidBillByReceiptId(receiptId, customerId);
        return ResponseEntity.ok(bill);
    }

    @GetMapping("/public/receipt")
    public ResponseEntity<PaidBillDTO> getBillByReceiptName(
            @RequestParam String receiptName,
            @RequestParam String tenant) {

        if (receiptName == null || receiptName.isEmpty() ||
                tenant == null || tenant.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            TenantContext.setTenant(tenant);

            PaidBillDTO bill = paymentService.getPaidBillByReceiptName(receiptName);
            return ResponseEntity.ok(bill);

        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/cancel")
    public ResponseEntity<String> cancelCharge(@RequestParam Long chargeId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String cancelledBy = authentication.getName();

        String creditNoteNumber;
        try {
            creditNoteNumber = chargeService.cancelCharge(chargeId, cancelledBy);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        ActivityLogger.log(
                cancelledBy,
                null,
                "Cancelled by: " + cancelledBy,
                chargeId.toString());
        String message = creditNoteNumber == null
                ? "Charge cancelled and ledger updated"
                : "Credit note created; invoice was not marked cancelled: " + creditNoteNumber;
        return ResponseEntity.ok(message);
    }

    @PostMapping("/cancel-payment")
    public ResponseEntity<String> cancelPayment(
            @RequestParam String receiptNumber) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String cancelledBy = authentication.getName();

        chargeService.cancelPayment(receiptNumber, cancelledBy);
        ActivityLogger.log(
                cancelledBy,
                null,
                "Cancelled by: " + cancelledBy,
                receiptNumber);
        return ResponseEntity.ok("Payment cancelled and ledger updated");
    }

    @GetMapping("/tax-invoice")
    public ResponseEntity<TaxInvoiceDTO> getTaxInvoice(@RequestParam String invoiceNumber) {
        return ResponseEntity.ok(taxInvoiceService.getTaxInvoice(invoiceNumber));
    }

    @GetMapping("/tax-invoice/{invoiceNumber}/print")
    public ResponseEntity<TaxInvoiceDTO> printTaxInvoice(@PathVariable String invoiceNumber,
            Authentication authentication) {
        String username = authentication == null ? "system" : authentication.getName();
        return ResponseEntity.ok(taxInvoiceService.printTaxInvoice(invoiceNumber, username));
    }

}
