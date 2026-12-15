package com.psi.Bijuli_Workspace.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.DiscountResponseDTO;
import com.psi.Bijuli_Workspace.service.DiscountService;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/discounts")
public class DiscountController {

    @Autowired
    private DiscountService discountService;

    /**
     * POST /api/discounts/apply
     * Apply a discount (silent credit adjustment) to a customer.
     */
    @PostMapping("/apply")
    public ResponseEntity<Map<String, String>> applyDiscount(@RequestBody ApplyDiscountRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String appliedBy = auth.getName();

        String result = discountService.applyDiscount(
                request.getCustomerId(),
                request.getDiscountAmount(),
                appliedBy,
                request.getReason());

        if ("Success".equals(result)) {
            ActivityLogger.log(appliedBy, request.getCustomerId(), "Discount Applied",
                    request.getDiscountAmount().toString());
            return ResponseEntity.ok(Map.of("message", "Discount applied successfully"));
        }

        return ResponseEntity.badRequest().body(Map.of("message", result));
    }

    @PostMapping("/{discountId}/cancel")
    public ResponseEntity<Map<String, String>> cancelDiscount(
            @PathVariable Long discountId, @RequestBody CancelDiscountRequest request) {
        String cancelledBy = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            var discount = discountService.cancelDiscount(discountId, cancelledBy, request.getReason());
            ActivityLogger.log(cancelledBy, discount.getLedgerEntry().getCustomer().getId(),
                    "Discount Cancelled", discountId.toString());
            return ResponseEntity.ok(Map.of("message", "Discount cancelled", "discountId", discountId.toString()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * GET /api/discounts/customer/{customerId}
     * Get all discounts given to a specific customer.
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<DiscountResponseDTO>> getDiscountsByCustomer(
            @PathVariable Long customerId) {
        List<DiscountResponseDTO> discounts = discountService.getDiscountsByCustomer(customerId);
        return ResponseEntity.ok(discounts);
    }

    /**
     * GET /api/discounts?startDate=2025-01-01&endDate=2025-12-31
     * Get all discounts given within a date range.
     */
    @GetMapping
    public ResponseEntity<List<DiscountResponseDTO>> getDiscountsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DiscountResponseDTO> discounts = discountService.getDiscountsByDateRange(startDate, endDate);
        return ResponseEntity.ok(discounts);
    }

    // ── Request body ────────────────────────────────────────────────────────────

    public static class ApplyDiscountRequest {
        private Long customerId;
        private BigDecimal discountAmount;
        private String reason;

        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }

        public BigDecimal getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class CancelDiscountRequest {
        private String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
