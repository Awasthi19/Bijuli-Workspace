package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DiscountResponseDTO {

    private Long discountId;
    private Long customerId;
    private String customerName;
    private String customerNo;
    private BigDecimal amount;
    private String reason;
    private LocalDateTime date;
    private String appliedBy;
    private BigDecimal balanceAfter;
    private LocalDateTime cancelledAt;
    private String cancelledBy;
    private String cancellationReason;

    public DiscountResponseDTO() {}

    public DiscountResponseDTO(Long discountId, Long customerId, String customerName,
            String customerNo, BigDecimal amount, String reason,
            LocalDateTime date, String appliedBy, BigDecimal balanceAfter) {
        this.discountId = discountId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerNo = customerNo;
        this.amount = amount;
        this.reason = reason;
        this.date = date;
        this.appliedBy = appliedBy;
        this.balanceAfter = balanceAfter;
    }

    public Long getDiscountId() { return discountId; }
    public void setDiscountId(Long discountId) { this.discountId = discountId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getAppliedBy() { return appliedBy; }
    public void setAppliedBy(String appliedBy) { this.appliedBy = appliedBy; }

    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public String getCancelledBy() { return cancelledBy; }
    public void setCancelledBy(String cancelledBy) { this.cancelledBy = cancelledBy; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
}
