package com.psi.Bijuli_Workspace.dto.additional_report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledChargeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledReceiptDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentMethodReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;


public class GeneralReportWithReceipts {
    // Basic report info
    private List<PaidBillDTO> paidBills;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalReceipts;
    private BigDecimal totalAmount;
    
    // Additional report data
    private List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport;
    private List<CancelledChargeDTO> cancelledCharges;
    private List<CancelledReceiptDTO> cancelledReceipts;
    private List<IndividualAdminChargesDTO> individualAdministrativeCharges;
    private BigDecimal discountAmount;
    
    // Getters and setters...

    public List<PaidBillDTO> getPaidBills() {
        return paidBills;
    }
    public void setPaidBills(List<PaidBillDTO> paidBills) {
        this.paidBills = paidBills;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    public Integer getTotalReceipts() {
        return totalReceipts;
    }
    public void setTotalReceipts(Integer totalReceipts) {
        this.totalReceipts = totalReceipts;
    }
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    public List<CollectorPaymentMethodReportDTO> getCollectorPaymentMethodReport() {
        return collectorPaymentMethodReport;
    }
    public void setCollectorPaymentMethodReport(List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport) {
        this.collectorPaymentMethodReport = collectorPaymentMethodReport;
    }
    public List<CancelledChargeDTO> getCancelledCharges() {
        return cancelledCharges;
    }
    public void setCancelledCharges(List<CancelledChargeDTO> cancelledCharges) {
        this.cancelledCharges = cancelledCharges;
    }
    public List<CancelledReceiptDTO> getCancelledReceipts() {
        return cancelledReceipts;
    }
    public void setCancelledReceipts(List<CancelledReceiptDTO> cancelledReceipts) {
        this.cancelledReceipts = cancelledReceipts;
    }
    public List<IndividualAdminChargesDTO> getIndividualAdministrativeCharges() {
        return individualAdministrativeCharges;
    }
    public void setIndividualAdministrativeCharges(List<IndividualAdminChargesDTO> individualAdministrativeCharges) {
        this.individualAdministrativeCharges = individualAdministrativeCharges;
    }
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    

}