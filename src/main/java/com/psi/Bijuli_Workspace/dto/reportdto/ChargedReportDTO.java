package com.psi.Bijuli_Workspace.dto.reportdto;

import java.util.List;

public class ChargedReportDTO {
    private List<ChargedReportRowDTO> rows;
    private ChargedReportSummaryDTO summary;
    private List<CollectorPaymentMethodReportDTO> collectionBreakdown;
    private List<IndividualAdminChargesDTO> administrativeChargesBreakdown;

    public List<ChargedReportRowDTO> getRows() { return rows; }
    public void setRows(List<ChargedReportRowDTO> rows) { this.rows = rows; }
    public ChargedReportSummaryDTO getSummary() { return summary; }
    public void setSummary(ChargedReportSummaryDTO summary) { this.summary = summary; }
    public List<CollectorPaymentMethodReportDTO> getCollectionBreakdown() { return collectionBreakdown; }
    public void setCollectionBreakdown(List<CollectorPaymentMethodReportDTO> collectionBreakdown) { this.collectionBreakdown = collectionBreakdown; }
    public List<IndividualAdminChargesDTO> getAdministrativeChargesBreakdown() { return administrativeChargesBreakdown; }
    public void setAdministrativeChargesBreakdown(List<IndividualAdminChargesDTO> administrativeChargesBreakdown) { this.administrativeChargesBreakdown = administrativeChargesBreakdown; }
}
