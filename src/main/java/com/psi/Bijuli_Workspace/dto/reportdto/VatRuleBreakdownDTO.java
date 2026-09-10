package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public record VatRuleBreakdownDTO(
        BigDecimal vatPercent,
        long invoiceCount,
        BigDecimal taxableAmount,
        BigDecimal vatAmount,
        BigDecimal vatExemptAmount,
        BigDecimal invoiceTotal) {
}
