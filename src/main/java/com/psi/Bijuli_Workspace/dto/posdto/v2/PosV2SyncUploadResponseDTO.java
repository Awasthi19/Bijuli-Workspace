package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.util.ArrayList;
import java.util.List;

public class PosV2SyncUploadResponseDTO {
    private String syncSessionId;
    private List<PosV2ReadingResultDTO> readingResults = new ArrayList<>();
    private List<PosV2PaymentResultDTO> paymentResults = new ArrayList<>();
    private PosV2SyncSummaryDTO summary;

    public String getSyncSessionId() {
        return syncSessionId;
    }

    public void setSyncSessionId(String syncSessionId) {
        this.syncSessionId = syncSessionId;
    }

    public List<PosV2ReadingResultDTO> getReadingResults() {
        return readingResults;
    }

    public void setReadingResults(List<PosV2ReadingResultDTO> readingResults) {
        this.readingResults = readingResults;
    }

    public List<PosV2PaymentResultDTO> getPaymentResults() {
        return paymentResults;
    }

    public void setPaymentResults(List<PosV2PaymentResultDTO> paymentResults) {
        this.paymentResults = paymentResults;
    }

    public PosV2SyncSummaryDTO getSummary() {
        return summary;
    }

    public void setSummary(PosV2SyncSummaryDTO summary) {
        this.summary = summary;
    }
}
