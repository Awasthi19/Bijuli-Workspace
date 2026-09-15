package com.psi.Bijuli_Workspace.dto.ird;

public record IrdExportResponse(
        boolean success,
        String message,
        boolean firstExport,
        IrdPeriodReportDTO report) {
}
