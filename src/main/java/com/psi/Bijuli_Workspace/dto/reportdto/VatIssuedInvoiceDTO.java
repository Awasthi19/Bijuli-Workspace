package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public record VatIssuedInvoiceDTO(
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
        int printCount,
        String copyLabel,
        BigDecimal vatExemptAmount) {
}
