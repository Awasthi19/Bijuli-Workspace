package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class PaymentMethodEntry {
    private String prefix;
    private String methodName; // resolved from payment_method table
    private BigDecimal amount;
    private String minReceipt;
    private String maxReceipt;
    // getters/setters

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMinReceipt() {
        return minReceipt;
    }

    public void setMinReceipt(String minReceipt) {
        this.minReceipt = minReceipt;
    }

    public String getMaxReceipt() {
        return maxReceipt;
    }

    public void setMaxReceipt(String maxReceipt) {
        this.maxReceipt = maxReceipt;
    }

}
