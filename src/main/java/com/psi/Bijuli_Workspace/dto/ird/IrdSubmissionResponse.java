package com.psi.Bijuli_Workspace.dto.ird;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import java.util.List;

public record IrdSubmissionResponse(
        IrdPeriodListDTO summary,
        List<CbmsSyncResult> invoiceResults,
        List<CbmsSyncResult> creditNoteResults) {
}
