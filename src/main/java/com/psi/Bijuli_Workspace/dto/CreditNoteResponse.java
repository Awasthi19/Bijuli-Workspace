package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreditNoteResponse(
        BigDecimal localTaxExemptReturnValue,
        BigDecimal taxableReturn,
        BigDecimal totalInvoiceAmount,
        BigDecimal tax,
        String invoiceNumber,
        String creditNoteNumber,
        String buyerName,
        String buyerPan,
        LocalDate date) {

    /**
     * Compatibility constructor for credit-note creation callers. The report
     * response intentionally does not expose creation, CBMS, or export data.
     */
    public CreditNoteResponse(String creditNoteNumber, String originalInvoiceNumber,
            LocalDate creditNoteDate, String customer, String reason, BigDecimal taxableAmount,
            BigDecimal vat, BigDecimal total, boolean synced, java.time.LocalDateTime createdAt,
            String createdBy, String status, String cbmsCode, String message) {
        this(exemptReturn(total, taxableAmount, vat), taxableAmount, null, vat,
                originalInvoiceNumber, creditNoteNumber, customer, null, creditNoteDate);
    }

    private static BigDecimal exemptReturn(BigDecimal total, BigDecimal taxable, BigDecimal tax) {
        BigDecimal totalValue = total == null ? BigDecimal.ZERO : total;
        BigDecimal taxableValue = taxable == null ? BigDecimal.ZERO : taxable;
        BigDecimal taxValue = tax == null ? BigDecimal.ZERO : tax;
        return totalValue.subtract(taxableValue).subtract(taxValue).max(BigDecimal.ZERO);
    }
}
