package com.psi.Bijuli_Workspace.dto.reportdto;

import java.time.LocalDate;
import java.util.List;

public record VatIssuedReportDTO(
        LocalDate startDate,
        LocalDate endDate,
        List<VatRuleBreakdownDTO> vatRuleBreakdown,
        VatIssuedSummaryDTO summary) {
}
