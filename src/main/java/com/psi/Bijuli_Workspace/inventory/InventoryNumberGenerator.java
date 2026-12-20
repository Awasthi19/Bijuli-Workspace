package com.psi.Bijuli_Workspace.inventory;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

/** Generates tenant-local, fiscal-year references with atomic database counters. */
@Service
public class InventoryNumberGenerator {
    private final JdbcTemplate db;

    public InventoryNumberGenerator(JdbcTemplate db) { this.db = db; }

    public String document(String type) {
        String prefix = switch (type) {
            case "SALE" -> "INV";
            case "PURCHASE" -> "PUR";
            case "SALE_RETURN" -> "CR";
            case "PURCHASE_RETURN" -> "PR";
            case "OPENING" -> "OPN";
            default -> throw new IllegalArgumentException("Unsupported inventory document type: " + type);
        };
        return fiscalNumber(prefix, "inv_document", "document_no");
    }

    public String payment(String type) {
        String prefix = switch (type) {
            case "BUYER_RECEIPT" -> "RC";
            case "SUPPLIER_PAYMENT" -> "PAY";
            case "BUYER_REFUND" -> "BRF";
            case "SUPPLIER_REFUND" -> "PRF";
            default -> throw new IllegalArgumentException("Unsupported inventory payment type: " + type);
        };
        return fiscalNumber(prefix, "inv_payment", "payment_no");
    }

    public String party() { return globalNumber("PTY", "inv_party", "code"); }
    public String product() { return globalNumber("PRD", "inv_product", "sku"); }

    private String fiscalNumber(String prefix, String table, String column) {
        BSDate today = BSDateConverter.getCurrentBSDate();
        int fiscalYear = today.getBsMonth() >= 4 ? today.getBsYear() : today.getBsYear() - 1;
        return next(prefix, fiscalYear, table, column);
    }

    private String globalNumber(String prefix, String table, String column) {
        return next(prefix, 0, table, column);
    }

    private String next(String prefix, int fiscalYear, String table, String column) {
        // table and column are constants selected by the methods above.
        String match = prefix + "-" + (fiscalYear == 0 ? "" : yearCode(fiscalYear) + "-");
        String regex = "^" + match + "([0-9]+)$";
        String like = match + "%";
        String sql = "INSERT INTO inv_number_counter(number_prefix,fiscal_year,last_number) "
                + "SELECT ?,?,COALESCE(MAX(NULLIF(substring(" + column + " FROM ?),'')::bigint),0)+1 "
                + "FROM " + table + " WHERE " + column + " LIKE ? "
                + "ON CONFLICT(number_prefix,fiscal_year) DO UPDATE "
                + "SET last_number=inv_number_counter.last_number+1 RETURNING last_number";
        long sequence = db.queryForObject(sql, Long.class, prefix, fiscalYear, regex, like);
        return prefix + "-" + (fiscalYear == 0 ? "" : yearCode(fiscalYear) + "-") + String.format("%04d", sequence);
    }

    private static String yearCode(int fiscalYear) {
        int year = fiscalYear % 100;
        return "" + digitCode(year / 10) + digitCode(year % 10);
    }

    private static char digitCode(int digit) {
        return switch (digit) {
            case 0 -> 'J'; case 1 -> 'A'; case 2 -> 'B'; case 3 -> 'C'; case 4 -> 'D';
            case 5 -> 'E'; case 6 -> 'F'; case 7 -> 'G'; case 8 -> 'H'; case 9 -> 'I';
            default -> throw new IllegalArgumentException("Year digit is outside 0-9");
        };
    }
}
