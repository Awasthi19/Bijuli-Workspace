package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CancelledInvoiceDTO {
    Long getCharge_id();
    String getInvoice_number();
    BigDecimal getInvoice_total();
    Long getCustomer_id();
    String getCustomer_name();
    LocalDateTime getCancelled_date();
    String getStatus();
}
