package com.psi.Bijuli_Workspace.dto.nepalpay;

import jakarta.validation.constraints.NotBlank;

public class SingleTransactionQueryDto {
    @NotBlank
    private String validationTraceId;
    @NotBlank
    private String merchantId;
    @NotBlank
    private String acquirerId;
    private String instructionId;
    private String nQrTxnId;

    // Default constructor
    public SingleTransactionQueryDto() {
    }

    // Getters and setters
    public String getValidationTraceId() {
        return validationTraceId;
    }

    public void setValidationTraceId(String validationTraceId) {
        this.validationTraceId = validationTraceId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getAcquirerId() {
        return acquirerId;
    }

    public void setAcquirerId(String acquirerId) {
        this.acquirerId = acquirerId;
    }

    public String getInstructionId() {
        return instructionId;
    }

    public void setInstructionId(String instructionId) {
        this.instructionId = instructionId;
    }

    public String getNQrTxnId() {
        return nQrTxnId;
    }

    public void setNQrTxnId(String nQrTxnId) {
        this.nQrTxnId = nQrTxnId;
    }
}
