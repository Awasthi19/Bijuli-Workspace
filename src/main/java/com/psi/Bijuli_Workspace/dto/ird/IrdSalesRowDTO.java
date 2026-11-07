package com.psi.Bijuli_Workspace.dto.ird;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IrdSalesRowDTO(
        String date,
        String invoiceNumber,
        String buyerName,
        String buyerPan,
        BigDecimal vatExemptAmount,
        BigDecimal taxableAmount,
        BigDecimal vatAmount,
        BigDecimal totalInvoiceAmount,
        int bsYear,
        int bsMonth,
        boolean synced,
        LocalDateTime syncDate,
        String chargeDescription,
        int consumptionUnits,
        BigDecimal vatPercent) {
}
