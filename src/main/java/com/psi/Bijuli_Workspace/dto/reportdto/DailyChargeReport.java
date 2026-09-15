package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for daily charge report with breakdown by charge types and advance payments
 * including previous advance payments calculation
 */
public interface DailyChargeReport {
    LocalDate getTransaction_date();
    BigDecimal getTariff();
    BigDecimal getVat_collected();
    BigDecimal getAdministrative_charge();
    BigDecimal getPenalty_charge();
    BigDecimal getTotal_charges();
    BigDecimal getPrev_advance_payment();
    BigDecimal getTotal_charges_with_prev_advance();
    BigDecimal getTotal_credits();
}
