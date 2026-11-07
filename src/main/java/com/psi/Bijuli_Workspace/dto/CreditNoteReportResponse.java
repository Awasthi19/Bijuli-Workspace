package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

/**
 * Credit-note representation used by the credit-note report endpoint.
 *
 * A credit note in this system reverses the complete original invoice, so the
 * invoice field names and totals intentionally match the invoice response.
 */
public record CreditNoteReportResponse(
        String invoiceNumber,
        String creditNoteNumber,
        String customerNo,
        String customerName,
        String customerAddress,
        String customerPanNumber,
        String periodLabel,
        int consumptionUnits,
        BigDecimal taxableAmount,
        BigDecimal vatPercent,
        BigDecimal vatAmount,
        BigDecimal invoiceTotal,
        String invoiceDate,
        String creditNoteDateBs,
        String chargeDescription,
        String reason) {
}
