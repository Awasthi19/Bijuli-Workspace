package com.psi.Bijuli_Workspace.dto.ird;

public record IrdPeriodListDTO(
        int bsYear,
        int bsMonth,
        String monthName,
        String branchName,
        String branchPan,
        String overallSubmissionStatus,
        String periodExportStatus) {
}
