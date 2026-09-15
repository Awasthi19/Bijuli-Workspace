package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * The columns required by the paginated meter-reading report.
 *
 * This intentionally does not map the full MeterReadingCharge entity. The
 * entity contains CBMS/synchronization fields that are not part of this report.
 */
public interface MeterReadingReportProjection {
    Long getId();

    BigDecimal getAmount();

    int getYear();

    int getMonth();

    int getReading();

    int getConsumptionUnits();

    LocalDateTime getUploadDate();

    LocalDateTime getVerifiedDate();

    String getInvoiceNumber();
}
