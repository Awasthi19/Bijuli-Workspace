package com.psi.Bijuli_Workspace.dto.fonepay;

public class FonepayWebPaymentUrlResponse {

    private String timestamp;
    private String prn;
    private String paymentUrl;
    private String status;          // "SUCCESS" | "ERROR"
    private String errorMessage;

    public FonepayWebPaymentUrlResponse() {}

    public FonepayWebPaymentUrlResponse(String timestamp, String prn,
                                        String paymentUrl, String status,
                                        String errorMessage) {
        this.timestamp    = timestamp;
        this.prn          = prn;
        this.paymentUrl   = paymentUrl;
        this.status       = status;
        this.errorMessage = errorMessage;
    }

    public String getTimestamp()                            { return timestamp; }
    public void setTimestamp(String timestamp)              { this.timestamp = timestamp; }
    public String getPrn()                                  { return prn; }
    public void setPrn(String prn)                          { this.prn = prn; }
    public String getPaymentUrl()                           { return paymentUrl; }
    public void setPaymentUrl(String paymentUrl)            { this.paymentUrl = paymentUrl; }
    public String getStatus()                               { return status; }
    public void setStatus(String status)                    { this.status = status; }
    public String getErrorMessage()                         { return errorMessage; }
    public void setErrorMessage(String errorMessage)        { this.errorMessage = errorMessage; }
}
