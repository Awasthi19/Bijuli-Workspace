package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.util.List;

public class ReportDTO {
    private List<DailyChargeReportDTO> dailyChargeReport;
    private List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport;
    private List<CancelledChargeDTO> cancelledCharges;
    private List<CancelledReceiptDTO> cancelledReceipts;
    private List<IndividualAdminChargesDTO> individualAdministrativeCharges;

    private BigDecimal discountAmount;

    // Constructor
    public ReportDTO() {
    }

    public ReportDTO(List<DailyChargeReportDTO> dailyChargeReport, List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport, List<CancelledChargeDTO> cancelledCharges, List<CancelledReceiptDTO> cancelledReceipts, List<IndividualAdminChargesDTO> individualAdministrativeCharges, BigDecimal discountAmount) {
        this.dailyChargeReport = dailyChargeReport;
        this.collectorPaymentMethodReport = collectorPaymentMethodReport;
        this.cancelledCharges = cancelledCharges;
        this.cancelledReceipts = cancelledReceipts;
        this.individualAdministrativeCharges = individualAdministrativeCharges;
        this.discountAmount = discountAmount;
    }

    // Getters and Setters
    public List<DailyChargeReportDTO> getDailyChargeReport() {
        return dailyChargeReport;
    }
    public void setDailyChargeReport(List<DailyChargeReportDTO> dailyChargeReport) {
        this.dailyChargeReport = dailyChargeReport;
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