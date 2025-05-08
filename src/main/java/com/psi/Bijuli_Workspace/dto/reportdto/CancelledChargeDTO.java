package com.psi.Bijuli_Workspace.dto.reportdto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for cancelled charges
 */
public interface CancelledChargeDTO {
    Long getCharge_id();
    String getCharge_type();
    BigDecimal getCharge_amount();
    Long getCustomer_id();
    String getCustomer_name();
    LocalDateTime getPaid_date();
    LocalDateTime getCancelled_date();
    String getCharge_type_description();
}

