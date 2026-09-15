package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class TaxInvoiceDTO {
    private String invoiceNumber;

    private String customerNo;
    private String customerName;
    private String customerAddress;
    private String customerPanNumber;

    private String periodLabel;
    private int consumptionUnits;

    private BigDecimal taxableAmount;
    private BigDecimal vatPercent;
    private BigDecimal vatAmount;
    private BigDecimal invoiceTotal;

    private String invoiceDate;
    private String chargeDescription;
    private int printCount;
    private String copyLabel;
    private boolean synced;
    private boolean exported;
    private boolean invoiceCancelled;
    private String cbmsStatus;
    private String cbmsResponseCode;
    private String cbmsMessage;

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getCustomerPanNumber() {
        return customerPanNumber;
    }

    public void setCustomerPanNumber(String customerPanNumber) {
        this.customerPanNumber = customerPanNumber;
    }

    public String getPeriodLabel() {
        return periodLabel;
    }

    public void setPeriodLabel(String periodLabel) {
        this.periodLabel = periodLabel;
    }

    public int getConsumptionUnits() {
        return consumptionUnits;
    }

    public void setConsumptionUnits(int consumptionUnits) {
        this.consumptionUnits = consumptionUnits;
    }

    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }

    public void setTaxableAmount(BigDecimal taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public BigDecimal getVatPercent() {
        return vatPercent;
    }

    public void setVatPercent(BigDecimal vatPercent) {
        this.vatPercent = vatPercent;
    }

    public BigDecimal getVatAmount() {
        return vatAmount;
    }

    public void setVatAmount(BigDecimal vatAmount) {
        this.vatAmount = vatAmount;
    }

    public BigDecimal getInvoiceTotal() {
        return invoiceTotal;
    }

    public void setInvoiceTotal(BigDecimal invoiceTotal) {
        this.invoiceTotal = invoiceTotal;
    }

    public String getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(String invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getChargeDescription() {
        return chargeDescription;
    }

    public void setChargeDescription(String chargeDescription) {
        this.chargeDescription = chargeDescription;
    }

    public int getPrintCount() { return printCount; }
    public void setPrintCount(int printCount) { this.printCount = printCount; }
    public String getCopyLabel() { return copyLabel; }
    public void setCopyLabel(String copyLabel) { this.copyLabel = copyLabel; }
    public boolean isSynced() { return synced; }
    public void setSynced(boolean synced) { this.synced = synced; }
    public boolean isExported() { return exported; }
    public void setExported(boolean exported) { this.exported = exported; }
    public boolean isInvoiceCancelled() { return invoiceCancelled; }
    public void setInvoiceCancelled(boolean invoiceCancelled) { this.invoiceCancelled = invoiceCancelled; }
    public String getCbmsStatus() { return cbmsStatus; }
    public void setCbmsStatus(String cbmsStatus) { this.cbmsStatus = cbmsStatus; }
    public String getCbmsMessage() { return cbmsMessage; }
    public void setCbmsMessage(String cbmsMessage) { this.cbmsMessage = cbmsMessage; }
    public String getCbmsResponseCode() { return cbmsResponseCode; }
    public void setCbmsResponseCode(String cbmsResponseCode) { this.cbmsResponseCode = cbmsResponseCode; }
}
