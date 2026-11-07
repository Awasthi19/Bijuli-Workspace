package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public record CancelledInvoiceResponse(
        String invoiceNumber,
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
        String chargeDescription,
        boolean invoiceCancelled,
        String invoiceCancelledDate,
        String reason) {
}
