package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.math.BigDecimal;

public class PosV2PaymentIntentDTO {
    private String clientPaymentId;
    private Long customerId;
    private BigDecimal amount;
    private String paidBy;
    private String paymentMethod;
    private String paidAtDeviceTime;

    public String getClientPaymentId() {
        return clientPaymentId;
    }

    public void setClientPaymentId(String clientPaymentId) {
        this.clientPaymentId = clientPaymentId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(String paidBy) {
        this.paidBy = paidBy;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaidAtDeviceTime() {
        return paidAtDeviceTime;
    }

    public void setPaidAtDeviceTime(String paidAtDeviceTime) {
        this.paidAtDeviceTime = paidAtDeviceTime;
    }
}
