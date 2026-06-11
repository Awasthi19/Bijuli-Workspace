package com.psi.Bijuli_Workspace.dto.posdto.v2;

public class PosV2ReadingResultDTO {
    private Long customerId;
    private String status;
    private String message;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
