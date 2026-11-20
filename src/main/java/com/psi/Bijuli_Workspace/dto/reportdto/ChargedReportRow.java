package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

/**
 * Customer-wise billed/charged report row.
 */
public interface ChargedReportRow {
    Long getCustomerId();
    String getCustomerNumber();
    String getCustomerName();
    String getReceiptNo();
    Long getConsumptionUnits();
    BigDecimal getPreviousDue();
    BigDecimal getTariffCharged();
    BigDecimal getPenaltyCharged();
    BigDecimal getAdministrativeCharges();
    BigDecimal getTotalReceivable();
    BigDecimal getCollected();
    BigDecimal getClosingDue();
}
