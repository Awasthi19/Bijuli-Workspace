package com.psi.Bijuli_Workspace.dto.nepalpay;

import java.util.List;

public class TransactionReportResponseDto {
    private String timestamp;
    private String responseCode;
    private String responseStatus;
    private String responseMessage;
    private List<TransactionDetailDto> responseBody;

    // Default constructor
    public TransactionReportResponseDto() {
    }

    // Getters and setters
    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public String getResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(String responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    public List<TransactionDetailDto> getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(List<TransactionDetailDto> responseBody) {
        this.responseBody = responseBody;
    }
}