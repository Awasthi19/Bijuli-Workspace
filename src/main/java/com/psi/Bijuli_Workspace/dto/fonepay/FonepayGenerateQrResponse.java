package com.psi.Bijuli_Workspace.dto.fonepay;

import java.util.Map;

public class FonepayGenerateQrResponse {

    private String timestamp;
    private String prn;
    private String status;       // "SUCCESS" | "FAILED" | "ERROR"
    private String message;
    private String qrMessage;    // actual QR string/image data from Fonepay
    private Map<String, Object> rawResponse;

    public FonepayGenerateQrResponse() {}

    public FonepayGenerateQrResponse(String timestamp, String prn, String status,
                                     String message, String qrMessage,
                                     Map<String, Object> rawResponse) {
        this.timestamp   = timestamp;
        this.prn         = prn;
        this.status      = status;
        this.message     = message;
        this.qrMessage   = qrMessage;
        this.rawResponse = rawResponse;
    }

    public String getTimestamp()                            { return timestamp; }
    public void setTimestamp(String timestamp)              { this.timestamp = timestamp; }
    public String getPrn()                                  { return prn; }
    public void setPrn(String prn)                          { this.prn = prn; }
    public String getStatus()                               { return status; }
    public void setStatus(String status)                    { this.status = status; }
    public String getMessage()                              { return message; }
    public void setMessage(String message)                  { this.message = message; }
    public String getQrMessage()                            { return qrMessage; }
    public void setQrMessage(String qrMessage)              { this.qrMessage = qrMessage; }
    public Map<String, Object> getRawResponse()             { return rawResponse; }
    public void setRawResponse(Map<String, Object> r)       { this.rawResponse = r; }
}
