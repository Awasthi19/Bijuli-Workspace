package com.psi.Bijuli_Workspace.dto.nepalpay;

import java.util.Map;

public class GenerateQrResponse {
    private String timestamp;
    private String responseCode;
    private String responseStatus;
    private String responseMessage;
    private Map<String, String> data;

    // constructor
    public GenerateQrResponse() {
    }

    public GenerateQrResponse(String timestamp, String responseCode, String responseStatus, String responseMessage,
            Map<String, String> data) {
        this.timestamp = timestamp;
        this.responseCode = responseCode;
        this.responseStatus = responseStatus;
        this.responseMessage = responseMessage;
        this.data = data;
    }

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

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }
}
