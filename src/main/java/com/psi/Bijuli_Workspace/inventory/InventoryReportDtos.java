package com.psi.Bijuli_Workspace.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class InventoryReportDtos {
    private InventoryReportDtos() {}

    public record Summary(LocalDate from, LocalDate to, BigDecimal grossSales, BigDecimal salesReturns,
            BigDecimal netSales, BigDecimal grossPurchases, BigDecimal purchaseReturns, BigDecimal netPurchases,
            BigDecimal receipts, BigDecimal payments, BigDecimal buyerRefunds, BigDecimal supplierRefunds,
            BigDecimal closingReceivable, BigDecimal closingPayable, BigDecimal closingStockValue) {}

    public record DocumentRow(String groupBy, String key, LocalDate date, Long documentId, String documentNo,
            String type, Long accountId, String accountName, Long productId, String productName,
            BigDecimal quantity, BigDecimal subtotal, BigDecimal discount, BigDecimal tax, BigDecimal total) {}

    public record AccountRow(String role, String accountType, Long accountId, String accountCode, String accountName,
            BigDecimal openingBalance, BigDecimal invoices, BigDecimal returns, BigDecimal payments,
            BigDecimal refunds, BigDecimal closingBalance) {}

    public record StockRow(Long productId, String sku, String productName, String unit,
            BigDecimal openingQuantity, BigDecimal purchases, BigDecimal sales, BigDecimal returns,
            BigDecimal otherReversals, BigDecimal closingQuantity, BigDecimal closingStockValue) {}

    public record StockMovementRow(Long movementId, LocalDate date, Long documentId, String documentNo,
            String documentType, Long productId, String sku, String productName, String action,
            BigDecimal quantityDelta, BigDecimal valueDelta, BigDecimal runningQuantity,
            BigDecimal runningValue) {}

    public record Page<T>(int page, int size, long total, List<T> items) {}
}
