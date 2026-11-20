package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class ChargedReportRowDTO {
    private Long customerId;
    private String customerNumber;
    private String customerName;
    private String receiptNo;
    private Long consumptionUnits;
    private BigDecimal previousDue;
    private BigDecimal tariffCharged;
    private BigDecimal penaltyCharged;
    private BigDecimal administrativeCharges;
    private BigDecimal totalReceivable;
    private BigDecimal collected;
    private BigDecimal closingDue;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(String customerNumber) { this.customerNumber = customerNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public Long getConsumptionUnits() { return consumptionUnits; }
    public void setConsumptionUnits(Long consumptionUnits) { this.consumptionUnits = consumptionUnits; }
    public BigDecimal getPreviousDue() { return previousDue; }
    public void setPreviousDue(BigDecimal previousDue) { this.previousDue = previousDue; }
    public BigDecimal getTariffCharged() { return tariffCharged; }
    public void setTariffCharged(BigDecimal tariffCharged) { this.tariffCharged = tariffCharged; }
    public BigDecimal getPenaltyCharged() { return penaltyCharged; }
    public void setPenaltyCharged(BigDecimal penaltyCharged) { this.penaltyCharged = penaltyCharged; }
    public BigDecimal getAdministrativeCharges() { return administrativeCharges; }
    public void setAdministrativeCharges(BigDecimal administrativeCharges) { this.administrativeCharges = administrativeCharges; }
    public BigDecimal getTotalReceivable() { return totalReceivable; }
    public void setTotalReceivable(BigDecimal totalReceivable) { this.totalReceivable = totalReceivable; }
    public BigDecimal getCollected() { return collected; }
    public void setCollected(BigDecimal collected) { this.collected = collected; }
    public BigDecimal getClosingDue() { return closingDue; }
    public void setClosingDue(BigDecimal closingDue) { this.closingDue = closingDue; }
}
