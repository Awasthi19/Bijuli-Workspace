package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VatIssuedInvoiceDTO(
        String invoiceNumber,
        LocalDate invoiceDate,
        String customerNo,
        String customerName,
        String customerPanNumber,
        BigDecimal taxableAmount,
        BigDecimal vatPercent,
        BigDecimal vatAmount,
        BigDecimal vatExemptAmount,
        BigDecimal invoiceTotal) {
}
