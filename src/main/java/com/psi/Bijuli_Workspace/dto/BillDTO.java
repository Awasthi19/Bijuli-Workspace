package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BillDTO {
    private String receiptNumber;
    private LocalDateTime paymentDate;
    private BigDecimal totalAmount;
    private Long customerId;
    private List<ChargePaymentDTO> chargePayments;
    private BigDecimal balanceAfterPayment;

    // Getters and Setters
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public List<ChargePaymentDTO> getChargePayments() { return chargePayments; }
    public void setChargePayments(List<ChargePaymentDTO> chargePayments) { this.chargePayments = chargePayments; }
    public BigDecimal getBalanceAfterPayment() { return balanceAfterPayment; }
    public void setBalanceAfterPayment(BigDecimal balanceAfterPayment) { this.balanceAfterPayment = balanceAfterPayment; }
}
