package com.psi.Bijuli_Workspace.dto.posdto.v2;

import com.psi.Bijuli_Workspace.dto.PaidBillDTO;

public class PosV2PaymentResultDTO {
    private String clientPaymentId;
    private String status;
    private String message;
    private String serverReceiptNumber;
    private PaidBillDTO paidBill;

    public String getClientPaymentId() {
        return clientPaymentId;
    }

    public void setClientPaymentId(String clientPaymentId) {
        this.clientPaymentId = clientPaymentId;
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

    public String getServerReceiptNumber() {
        return serverReceiptNumber;
    }

    public void setServerReceiptNumber(String serverReceiptNumber) {
        this.serverReceiptNumber = serverReceiptNumber;
    }

    public PaidBillDTO getPaidBill() {
        return paidBill;
    }

    public void setPaidBill(PaidBillDTO paidBill) {
        this.paidBill = paidBill;
    }
}
