package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public interface CollectorPaymentRawDTO {
    String getCollector();
    String getPaymentPrefix();
    BigDecimal getAmount();
    String getMinReceipt();
    String getMaxReceipt();
}