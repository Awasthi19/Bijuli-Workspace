package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for cancelled receipts
 */
public interface CancelledReceiptDTO {
    Long getReceipt_id();
    String getReceipt_name();
    LocalDateTime getOriginal_date();
    LocalDateTime getCancelled_date();
    Long getCustomer_id();
    String getCustomer_no();
    String getCustomer_name();
    BigDecimal getTotal_credited_amount();
}
