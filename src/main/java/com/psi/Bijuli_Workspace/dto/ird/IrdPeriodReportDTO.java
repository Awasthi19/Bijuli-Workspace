package com.psi.Bijuli_Workspace.dto.ird;

import java.util.List;

public record IrdPeriodReportDTO(
        IrdPeriodListDTO summary,
        List<IrdSalesRowDTO> sales,
        List<IrdSalesReturnRowDTO> salesReturns) {
}
