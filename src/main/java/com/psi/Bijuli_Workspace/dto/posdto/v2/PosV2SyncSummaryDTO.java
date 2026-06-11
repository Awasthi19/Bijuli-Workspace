package com.psi.Bijuli_Workspace.dto.posdto.v2;

public class PosV2SyncSummaryDTO {
    private int totalReadings;
    private int totalPayments;
    private int successPayments;
    private int failedPayments;

    public int getTotalReadings() {
        return totalReadings;
    }

    public void setTotalReadings(int totalReadings) {
        this.totalReadings = totalReadings;
    }

    public int getTotalPayments() {
        return totalPayments;
    }

    public void setTotalPayments(int totalPayments) {
        this.totalPayments = totalPayments;
    }

    public int getSuccessPayments() {
        return successPayments;
    }

    public void setSuccessPayments(int successPayments) {
        this.successPayments = successPayments;
    }

    public int getFailedPayments() {
        return failedPayments;
    }

    public void setFailedPayments(int failedPayments) {
        this.failedPayments = failedPayments;
    }
}
