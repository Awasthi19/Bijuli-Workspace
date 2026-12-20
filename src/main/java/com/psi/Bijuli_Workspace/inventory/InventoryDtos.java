package com.psi.Bijuli_Workspace.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public final class InventoryDtos {
    private InventoryDtos() {}

    public record PartyRequest(@NotBlank String name, @NotBlank String kind,
            String phone, String pan, String address, Boolean active) {}
    public record PartyView(Long id, String code, String name, String kind, String phone, String pan,
            String address, boolean active) {}

    public record ProductRequest(@NotBlank String name, @NotBlank String unit,
            @NotNull @DecimalMin("0") BigDecimal salePrice, Boolean active) {}
    public record ProductView(Long id, String sku, String name, String unit, BigDecimal salePrice,
            boolean active, BigDecimal quantityOnHand, BigDecimal stockValue) {}

    public record LineRequest(@NotNull Long productId, @NotNull @DecimalMin(value = "0", inclusive = false)
            BigDecimal quantity, @DecimalMin("0") BigDecimal unitPrice, @DecimalMin("0") BigDecimal discount,
            @DecimalMin("0") BigDecimal taxRate, Long originalLineId) {}
    public record DocumentRequest(@NotBlank String type, @NotNull LocalDate documentDate, Long customerId,
            Long partyId, Long originalDocumentId, String remarks, @NotEmpty List<@Valid LineRequest> lines) {}
    public record LineView(Long id, Long productId, String sku, String productName, String unit, Long originalLineId,
            BigDecimal quantity, BigDecimal unitPrice, BigDecimal discount, BigDecimal taxRate,
            BigDecimal lineTotal, BigDecimal costAmount) {}
    public record DocumentView(Long id, String documentNo, String type, String status, LocalDate documentDate,
            Long customerId, Long partyId, String counterpartyCode, String counterpartyName,
            Long originalDocumentId, String remarks, BigDecimal subtotal,
            BigDecimal discountTotal, BigDecimal taxTotal, BigDecimal grandTotal, BigDecimal outstanding,
            LocalDateTime postedAt, List<LineView> lines) {}

    public record AllocationRequest(@NotNull Long documentId,
            @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal amount) {}
    public record PaymentRequest(@NotBlank String clientRequestId, @NotBlank String type, @NotNull LocalDate paymentDate, Long customerId,
            Long partyId, @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal amount,
            @NotBlank String method, String reference, String remarks, List<@Valid AllocationRequest> allocations) {}
    public record PaymentView(Long id, String paymentNo, String clientRequestId, String type, String status, LocalDate paymentDate,
            Long customerId, Long partyId, BigDecimal amount, String method, String reference, String remarks,
            List<AllocationRequest> allocations) {}
    public record ImmediatePaymentRequest(@NotBlank String method, String reference) {}
    public record PostedAndPaidView(DocumentView document, PaymentView payment) {}

    public record BalanceView(String accountType, Long customerId, Long partyId, BigDecimal balance) {}
    public record LedgerView(Long id, String accountType, Long customerId, Long partyId, Long documentId,
            Long paymentId, String action, BigDecimal debit, BigDecimal credit, LocalDateTime createdAt) {}
    public record StockMovementView(Long id, Long documentLineId, Long productId, String action,
            BigDecimal quantityDelta, BigDecimal valueDelta, LocalDateTime createdAt) {}
}
