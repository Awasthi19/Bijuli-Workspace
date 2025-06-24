package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public interface CollectorPaymentMethodReportDTO {
    String getCollector();
    BigDecimal getCashAmount();
    String getCashMinReceipt();
    String getCashMaxReceipt();
    BigDecimal getNepalPayAmount();
    String getNepalPayMinReceipt();
    String getNepalPayMaxReceipt();
    BigDecimal getWalletAmount();
    String getWalletMinReceipt();
    String getWalletMaxReceipt();
    BigDecimal getBankAmount();
    String getBankMinReceipt();
    String getBankMaxReceipt();
    BigDecimal getTotalAmount();
}
