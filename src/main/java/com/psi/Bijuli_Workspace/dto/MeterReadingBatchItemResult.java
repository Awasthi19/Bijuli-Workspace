package com.psi.Bijuli_Workspace.dto;

public class MeterReadingBatchItemResult {
    private final Long customerId;
    private final boolean success;
    private final String message;

    public MeterReadingBatchItemResult(Long customerId, boolean success, String message) {
        this.customerId = customerId;
        this.success = success;
        this.message = message;
    }

    public Long getCustomerId() { return customerId; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
