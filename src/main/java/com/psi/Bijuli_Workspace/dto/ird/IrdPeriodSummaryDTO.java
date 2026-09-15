package com.psi.Bijuli_Workspace.dto.ird;

public record IrdPeriodSummaryDTO(
        int bsYear,
        int bsMonth,
        String monthName,
        String branchName,
        String branchPan,
        String invoiceSubmissionStatus,
        int invoiceCount,
        int syncedInvoiceCount,
        int exportedInvoiceCount,
        String creditNoteSubmissionStatus,
        int creditNoteCount,
        int syncedCreditNoteCount,
        int exportedCreditNoteCount,
        String overallSubmissionStatus,
        String salesExportStatus,
        String salesReturnExportStatus,
        String periodExportStatus,
        boolean exported) {
}
