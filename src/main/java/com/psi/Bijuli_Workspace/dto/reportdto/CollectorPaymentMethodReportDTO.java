package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.util.List;

public class CollectorPaymentMethodReportDTO {
    private String collector;
    private BigDecimal totalAmount;
    private List<PaymentMethodEntry> paymentMethods; // dynamic, not fixed fields
    // getters/setters

    public String getCollector() {
        return collector;
    }

    public void setCollector(String collector) {
        this.collector = collector;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<PaymentMethodEntry> getPaymentMethods() {
        return paymentMethods;
    }

    public void setPaymentMethods(List<PaymentMethodEntry> paymentMethods) {
        this.paymentMethods = paymentMethods;
    }

}
