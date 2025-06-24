package com.psi.Bijuli_Workspace.dto.nepalpay;

import jakarta.validation.constraints.NotBlank;

public class SingleTransactionRequestDto {
    @NotBlank
    private String requestId;

    // Default constructor
    public SingleTransactionRequestDto() {
    }

    // Getter and setter
    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
