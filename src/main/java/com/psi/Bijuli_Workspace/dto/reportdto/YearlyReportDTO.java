package com.psi.Bijuli_Workspace.dto.reportdto;

import java.util.List;
import java.math.BigDecimal;

public class YearlyReportDTO {
    private List<MonthlyChargeReportDTO> monthlyChargeReport;
    private List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport;
    private List<CancelledChargeDTO> cancelledCharges;
    private List<CancelledReceiptDTO> cancelledReceipts;
    private List<IndividualAdminChargesDTO> individualAdministrativeCharges;

    private BigDecimal discountAmount;
    private BalanceSummary balanceSummary;

    // Constructor
    public YearlyReportDTO() {
    }

    public YearlyReportDTO(List<MonthlyChargeReportDTO> monthlyChargeReport,
            List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport,
            List<CancelledChargeDTO> cancelledCharges, List<CancelledReceiptDTO> cancelledReceipts,
            List<IndividualAdminChargesDTO> individualAdministrativeCharges, BigDecimal discountAmount, BalanceSummary balanceSummary) {
        this.monthlyChargeReport = monthlyChargeReport;
        this.collectorPaymentMethodReport = collectorPaymentMethodReport;
        this.cancelledCharges = cancelledCharges;
        this.cancelledReceipts = cancelledReceipts;
        this.individualAdministrativeCharges = individualAdministrativeCharges;
        this.discountAmount = discountAmount;
        this.balanceSummary = balanceSummary;
    }

    // Getters and Setters
    public List<MonthlyChargeReportDTO> getMonthlyChargeReport() {
        return monthlyChargeReport;
    }

    public void setMonthlyChargeReport(List<MonthlyChargeReportDTO> monthlyChargeReport) {
        this.monthlyChargeReport = monthlyChargeReport;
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

    public BalanceSummary getBalanceSummary() {
        return balanceSummary;
    }

    public void setBalanceSummary(BalanceSummary balanceSummary) {
        this.balanceSummary = balanceSummary;
    }

}