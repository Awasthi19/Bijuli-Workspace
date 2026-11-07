package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreditNoteResponse(
        BigDecimal localTaxExemptReturnValue,
        BigDecimal taxableReturn,
        BigDecimal totalInvoiceAmount,
        BigDecimal vatAmount,
        String invoiceNumber,
        String creditNoteNumber,
        String customerName,
        String customerPanNumber,
        String creditNoteDateBs,
        String invoiceDate,
        String reason,
        String customerNo,
        String customerAddress,
        String periodLabel,
        String chargeDescription,
        Integer consumptionUnits,
        String unit,
        BigDecimal totalReturn,
        BigDecimal vatPercent,
        boolean synced,
        boolean exported) {

    /**
     * Compatibility constructor for existing credit-note creation callers.
     */
    public CreditNoteResponse(String creditNoteNumber, String originalInvoiceNumber,
            LocalDate creditNoteDate, String customer, String reason, BigDecimal taxableAmount,
            BigDecimal vat, BigDecimal total, boolean synced, java.time.LocalDateTime createdAt,
            String createdBy, String status, String cbmsCode, String message) {
        this(
                exemptReturn(total, taxableAmount, vat), taxableAmount, null, vat,
                originalInvoiceNumber, creditNoteNumber, customer, null,
                null, null, reason,
                null, null, null, null, null, null, null, null,
                synced, false);
    }

    private static BigDecimal exemptReturn(BigDecimal total, BigDecimal taxable, BigDecimal tax) {
        BigDecimal totalValue = total == null ? BigDecimal.ZERO : total;
        BigDecimal taxableValue = taxable == null ? BigDecimal.ZERO : taxable;
        BigDecimal taxValue = tax == null ? BigDecimal.ZERO : tax;
        return totalValue.subtract(taxableValue).subtract(taxValue).max(BigDecimal.ZERO);
    }
}
