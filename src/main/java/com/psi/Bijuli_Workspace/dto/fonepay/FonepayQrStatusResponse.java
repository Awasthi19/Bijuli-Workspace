package com.psi.Bijuli_Workspace.dto.fonepay;

import java.util.Map;

public class FonepayQrStatusResponse {

    private String timestamp;
    private String prn;
    private String paymentStatus;    // "PAID" | "PENDING"
    private Map<String, Object> rawResponse;

    public FonepayQrStatusResponse() {}

    public FonepayQrStatusResponse(String timestamp, String prn,
                                   String paymentStatus,
                                   Map<String, Object> rawResponse) {
        this.timestamp     = timestamp;
        this.prn           = prn;
        this.paymentStatus = paymentStatus;
        this.rawResponse   = rawResponse;
    }

    public String getTimestamp()                            { return timestamp; }
    public void setTimestamp(String timestamp)              { this.timestamp = timestamp; }
    public String getPrn()                                  { return prn; }
    public void setPrn(String prn)                          { this.prn = prn; }
    public String getPaymentStatus()                        { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus)      { this.paymentStatus = paymentStatus; }
    public Map<String, Object> getRawResponse()             { return rawResponse; }
    public void setRawResponse(Map<String, Object> r)       { this.rawResponse = r; }
}
