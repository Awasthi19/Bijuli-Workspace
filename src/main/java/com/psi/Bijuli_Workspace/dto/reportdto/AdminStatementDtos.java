package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.util.List;

public final class AdminStatementDtos {
    private AdminStatementDtos() {
    }

    public record StatementRow(String rowType, Long receiptId, String receiptNumber,
            String paymentDate, Long chargeId, String chargeType, String chargeName,
            BigDecimal amount) {
    }

    public record Statement(int page, int size, long totalReceipts, int totalPages,
            boolean hasNext, List<StatementRow> rows) {
    }
}
