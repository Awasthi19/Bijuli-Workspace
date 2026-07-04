package com.psi.Bijuli_Workspace.dto;

import java.util.List;

import com.psi.Bijuli_Workspace.model.PaymentMethod;

public class CounterSettingResponse {
    private List<PaymentMethod> paymentMethods;
    private Boolean hasOfficeReceiptCopy;

    public CounterSettingResponse(List<PaymentMethod> paymentMethods, Boolean hasOfficeReceiptCopy) {
        this.paymentMethods = paymentMethods;
        this.hasOfficeReceiptCopy = hasOfficeReceiptCopy;
    }

    public List<PaymentMethod> getPaymentMethods() { return paymentMethods; }
    public void setPaymentMethods(List<PaymentMethod> paymentMethods) { this.paymentMethods = paymentMethods; }

    public Boolean getHasOfficeReceiptCopy() { return hasOfficeReceiptCopy; }
    public void setHasOfficeReceiptCopy(Boolean hasOfficeReceiptCopy) { this.hasOfficeReceiptCopy = hasOfficeReceiptCopy; }
}
