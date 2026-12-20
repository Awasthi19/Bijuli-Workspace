package com.psi.Bijuli_Workspace.inventory;

import static com.psi.Bijuli_Workspace.inventory.InventoryReportDtos.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryReportService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private final JdbcTemplate db;

    public InventoryReportService(JdbcTemplate db) { this.db = db; }

    private static void dates(LocalDate from, LocalDate to) {
        if (from == null || to == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from and to are required");
        if (from.isAfter(to)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from must be on or before to");
    }
    private static BigDecimal nz(BigDecimal value) { return value == null ? ZERO : value; }
    private BigDecimal scalar(String sql, Object... args) { return nz(db.queryForObject(sql, BigDecimal.class, args)); }

    @Transactional(readOnly = true)
    public Summary summary(LocalDate from, LocalDate to) {
        dates(from, to);
        BigDecimal sales = scalar("SELECT COALESCE(SUM(grand_total),0) FROM inv_document WHERE type='SALE' AND status='POSTED' AND document_date BETWEEN ? AND ?", from, to);
        BigDecimal saleReturns = scalar("SELECT COALESCE(SUM(grand_total),0) FROM inv_document WHERE type='SALE_RETURN' AND status='POSTED' AND document_date BETWEEN ? AND ?", from, to);
        BigDecimal purchases = scalar("SELECT COALESCE(SUM(grand_total),0) FROM inv_document WHERE type='PURCHASE' AND status='POSTED' AND document_date BETWEEN ? AND ?", from, to);
        BigDecimal purchaseReturns = scalar("SELECT COALESCE(SUM(grand_total),0) FROM inv_document WHERE type='PURCHASE_RETURN' AND status='POSTED' AND document_date BETWEEN ? AND ?", from, to);
        BigDecimal receipts = scalar("SELECT COALESCE(SUM(amount),0) FROM inv_payment WHERE type='BUYER_RECEIPT' AND status='POSTED' AND payment_date BETWEEN ? AND ?", from, to);
        BigDecimal payments = scalar("SELECT COALESCE(SUM(amount),0) FROM inv_payment WHERE type='SUPPLIER_PAYMENT' AND status='POSTED' AND payment_date BETWEEN ? AND ?", from, to);
        BigDecimal buyerRefunds = scalar("SELECT COALESCE(SUM(amount),0) FROM inv_payment WHERE type='BUYER_REFUND' AND status='POSTED' AND payment_date BETWEEN ? AND ?", from, to);
        BigDecimal supplierRefunds = scalar("SELECT COALESCE(SUM(amount),0) FROM inv_payment WHERE type='SUPPLIER_REFUND' AND status='POSTED' AND payment_date BETWEEN ? AND ?", from, to);
        BigDecimal receivable = scalar("SELECT COALESCE(SUM(CASE WHEN e.account_type='BUYER' THEN e.debit-e.credit ELSE 0 END),0) FROM inv_balance_entry e LEFT JOIN inv_document d ON d.id=e.document_id LEFT JOIN inv_payment p ON p.id=e.payment_id WHERE COALESCE(d.document_date,p.payment_date)<=?", to);
        BigDecimal payable = scalar("SELECT COALESCE(SUM(CASE WHEN e.account_type='SUPPLIER' THEN e.credit-e.debit ELSE 0 END),0) FROM inv_balance_entry e LEFT JOIN inv_document d ON d.id=e.document_id LEFT JOIN inv_payment p ON p.id=e.payment_id WHERE COALESCE(d.document_date,p.payment_date)<=?", to);
        BigDecimal stock = scalar("SELECT COALESCE(SUM(m.value_delta),0) FROM inv_stock_movement m JOIN inv_document_line l ON l.id=m.document_line_id JOIN inv_document d ON d.id=l.document_id WHERE d.document_date<=?", to);
        return new Summary(from,to,sales,saleReturns,sales.subtract(saleReturns),purchases,purchaseReturns,
                purchases.subtract(purchaseReturns),receipts,payments,buyerRefunds,supplierRefunds,receivable,payable,stock);
    }

    @Transactional(readOnly = true)
    public List<DocumentRow> documents(LocalDate from, LocalDate to, String type, String groupBy) {
        dates(from,to);
        String normalizedType = type == null ? null : type.trim().toUpperCase();
        String grouping = groupBy == null ? "DOCUMENT" : groupBy.trim().toUpperCase();
        if (normalizedType == null || !(normalizedType.equals("SALE") || normalizedType.equals("PURCHASE")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"type must be SALE or PURCHASE");
        if (!List.of("DOCUMENT","DAY","ACCOUNT","PRODUCT").contains(grouping))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"groupBy must be DOCUMENT, DAY, ACCOUNT or PRODUCT");
        String returnType=normalizedType.equals("SALE")?"SALE_RETURN":"PURCHASE_RETURN";
        if (grouping.equals("DOCUMENT")) {
            String documentSql="SELECT 'DOCUMENT' AS group_by,d.id::text AS report_key,d.document_date,d.id AS document_id,d.document_no,d.type,d.counterparty_name,(SELECT COALESCE(SUM(l.quantity),0) FROM inv_document_line l WHERE l.document_id=d.id) AS quantity,d.subtotal,d.discount_total,d.tax_total,d.grand_total FROM inv_document d WHERE d.status='POSTED' AND d.type IN (?,?) AND d.document_date BETWEEN ? AND ? ORDER BY d.document_date,d.id";
            return db.query(documentSql,(rs,n)->new DocumentRow(rs.getString("group_by"),rs.getString("report_key"),rs.getDate("document_date").toLocalDate(),
                    rs.getLong("document_id"),rs.getString("document_no"),rs.getString("type"),null,rs.getString("counterparty_name"),
                    null,null,nz(rs.getBigDecimal("quantity")),nz(rs.getBigDecimal("subtotal")),nz(rs.getBigDecimal("discount_total")),
                    nz(rs.getBigDecimal("tax_total")),nz(rs.getBigDecimal("grand_total"))),normalizedType,returnType,from,to);
        }
        String select, group, order;
        switch (grouping) {
            case "DAY" -> { select="d.document_date::text AS key,d.document_date AS report_date,NULL::bigint AS doc_id,NULL::text AS doc_no,NULL::bigint AS account_id,NULL::text AS account_name,NULL::bigint AS product_id,NULL::text AS product_name"; group="d.document_date"; order="d.document_date"; }
            case "ACCOUNT" -> { select="COALESCE(d.customer_id,d.party_id)::text AS key,d.document_date AS report_date,NULL::bigint AS doc_id,NULL::text AS doc_no,COALESCE(d.customer_id,d.party_id) AS account_id,d.counterparty_name AS account_name,NULL::bigint AS product_id,NULL::text AS product_name"; group="COALESCE(d.customer_id,d.party_id),d.counterparty_name,d.document_date"; order="account_name,d.document_date"; }
            case "PRODUCT" -> { select="l.product_id::text AS key,d.document_date AS report_date,NULL::bigint AS doc_id,NULL::text AS doc_no,NULL::bigint AS account_id,NULL::text AS account_name,l.product_id,l.product_name_snapshot AS product_name"; group="l.product_id,l.product_name_snapshot,d.document_date"; order="product_name,d.document_date"; }
            default -> { select="d.id::text AS key,d.document_date AS report_date,d.id AS doc_id,d.document_no,NULL::bigint AS account_id,d.counterparty_name AS account_name,NULL::bigint AS product_id,NULL::text AS product_name"; group="d.id,d.document_date,d.document_no,d.counterparty_name"; order="d.document_date,d.id"; }
        }
        String sql="SELECT '"+grouping+"' AS group_by,"+select+",d.type,SUM(l.quantity) AS quantity,SUM(l.quantity*l.unit_price) AS subtotal,SUM(l.discount) AS discount,SUM(l.line_total-(l.quantity*l.unit_price-l.discount)) AS tax,SUM(l.line_total) AS total FROM inv_document d JOIN inv_document_line l ON l.document_id=d.id WHERE d.status='POSTED' AND d.type IN (?,?) AND d.document_date BETWEEN ? AND ? GROUP BY "+group+",d.type ORDER BY "+order;
        return db.query(sql,(rs,n)->new DocumentRow(rs.getString("group_by"),rs.getString("key"),rs.getDate("report_date").toLocalDate(),
                nullableLong(rs,"doc_id"),rs.getString("doc_no"),rs.getString("type"),nullableLong(rs,"account_id"),rs.getString("account_name"),
                nullableLong(rs,"product_id"),rs.getString("product_name"),nz(rs.getBigDecimal("quantity")),nz(rs.getBigDecimal("subtotal")),
                nz(rs.getBigDecimal("discount")),nz(rs.getBigDecimal("tax")),nz(rs.getBigDecimal("total"))),normalizedType,returnType,from,to);
    }

    @Transactional(readOnly = true)
    public List<AccountRow> accounts(LocalDate from, LocalDate to, String role) {
        dates(from,to);
        String r=role==null?"BUYER":role.trim().toUpperCase();
        if(!r.equals("BUYER")&&!r.equals("SUPPLIER")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"role must be BUYER or SUPPLIER");
        String identity=r.equals("BUYER")?"COALESCE(customer_id,party_id)":"party_id";
        String accountType=r.equals("BUYER")?"CASE WHEN customer_id IS NULL THEN 'PARTY' ELSE 'CUSTOMER' END":"'PARTY'";
        String delta=r.equals("BUYER")?"debit-credit":"credit-debit";
        String source=r.equals("BUYER")?"(SELECT id,customer_no AS code,customers_name_english AS name,'CUSTOMER' AS source FROM customer UNION ALL SELECT id,code,name,'PARTY' AS source FROM inv_party WHERE kind IN ('BUYER','BOTH'))":"SELECT id,code,name,'PARTY' AS source FROM inv_party WHERE kind IN ('SUPPLIER','BOTH')";
        String sql="WITH accounts AS ("+source+"), entries AS (SELECT e.*,COALESCE(d.document_date,p.payment_date) AS entry_date,d.type AS document_type,p.type AS payment_type FROM inv_balance_entry e LEFT JOIN inv_document d ON d.id=e.document_id LEFT JOIN inv_payment p ON p.id=e.payment_id WHERE e.account_type=?), totals AS (SELECT "+identity+" AS account_id,"+accountType+" AS source, SUM(CASE WHEN entry_date<? THEN "+delta+" ELSE 0 END) AS opening, SUM(CASE WHEN entry_date BETWEEN ? AND ? AND document_type IN ('SALE','PURCHASE') THEN "+delta+" ELSE 0 END) AS invoices, SUM(CASE WHEN entry_date BETWEEN ? AND ? AND document_type IN ('SALE_RETURN','PURCHASE_RETURN') THEN -("+delta+") ELSE 0 END) AS returns, SUM(CASE WHEN entry_date BETWEEN ? AND ? AND payment_type IN ('BUYER_RECEIPT','SUPPLIER_PAYMENT') THEN -("+delta+") ELSE 0 END) AS payments, SUM(CASE WHEN entry_date BETWEEN ? AND ? AND payment_type IN ('BUYER_REFUND','SUPPLIER_REFUND') THEN "+delta+" ELSE 0 END) AS refunds, SUM(CASE WHEN entry_date<=? THEN "+delta+" ELSE 0 END) AS closing FROM entries GROUP BY "+identity+","+accountType+") SELECT ? AS role,a.source AS account_type,a.id,a.code,a.name,COALESCE(t.opening,0) opening,COALESCE(t.invoices,0) invoices,COALESCE(t.returns,0) returns,COALESCE(t.payments,0) payments,COALESCE(t.refunds,0) refunds,COALESCE(t.closing,0) closing FROM accounts a LEFT JOIN totals t ON t.account_id=a.id AND t.source=a.source WHERE COALESCE(t.opening,0)<>0 OR COALESCE(t.invoices,0)<>0 OR COALESCE(t.returns,0)<>0 OR COALESCE(t.payments,0)<>0 OR COALESCE(t.refunds,0)<>0 OR COALESCE(t.closing,0)<>0 ORDER BY a.name,a.id";
        Object[] args={r,from,from,to,from,to,from,to,from,to,to,r};
        return db.query(sql,(rs,n)->new AccountRow(rs.getString("role"),rs.getString("account_type"),rs.getLong("id"),rs.getString("code"),rs.getString("name"),rs.getBigDecimal("opening"),rs.getBigDecimal("invoices"),rs.getBigDecimal("returns"),rs.getBigDecimal("payments"),rs.getBigDecimal("refunds"),rs.getBigDecimal("closing")),args);
    }

    @Transactional(readOnly = true)
    public List<StockRow> stockSummary(LocalDate from, LocalDate to) {
        dates(from,to);
        String sql="SELECT p.id,p.sku,p.name,p.unit,COALESCE(SUM(CASE WHEN d.document_date<? THEN m.quantity_delta ELSE 0 END),0) opening,COALESCE(SUM(CASE WHEN d.document_date BETWEEN ? AND ? AND d.type='PURCHASE' AND m.action='POST' THEN m.quantity_delta ELSE 0 END),0) purchases,COALESCE(SUM(CASE WHEN d.document_date BETWEEN ? AND ? AND d.type='SALE' AND m.action='POST' THEN -m.quantity_delta ELSE 0 END),0) sales,COALESCE(SUM(CASE WHEN d.document_date BETWEEN ? AND ? AND d.type IN ('SALE_RETURN','PURCHASE_RETURN') AND m.action='POST' THEN m.quantity_delta ELSE 0 END),0) returns,COALESCE(SUM(CASE WHEN d.document_date BETWEEN ? AND ? AND m.action='REVERSAL' THEN m.quantity_delta ELSE 0 END),0) reversals,COALESCE(SUM(CASE WHEN d.document_date<=? THEN m.quantity_delta ELSE 0 END),0) closing,COALESCE(SUM(CASE WHEN d.document_date<=? THEN m.value_delta ELSE 0 END),0) stock_value FROM inv_product p LEFT JOIN inv_stock_movement m ON m.product_id=p.id LEFT JOIN inv_document_line l ON l.id=m.document_line_id LEFT JOIN inv_document d ON d.id=l.document_id GROUP BY p.id,p.sku,p.name,p.unit ORDER BY p.name,p.id";
        Object[] args={from,from,to,from,to,from,to,from,to,to,to};
        return db.query(sql,(rs,n)->new StockRow(rs.getLong("id"),rs.getString("sku"),rs.getString("name"),rs.getString("unit"),rs.getBigDecimal("opening"),rs.getBigDecimal("purchases"),rs.getBigDecimal("sales"),rs.getBigDecimal("returns"),rs.getBigDecimal("reversals"),rs.getBigDecimal("closing"),rs.getBigDecimal("stock_value")),args);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementRow> stockMovements(LocalDate from, LocalDate to, Long productId, int page, int size) {
        dates(from,to);
        if(page<0||size<1||size>200) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"page must be >= 0 and size must be 1 to 200");
        String productFilter=productId==null?"":" AND m.product_id=?";
        Object[] countArgs=productId==null?new Object[]{from,to}:new Object[]{from,to,productId};
        Long total=db.queryForObject("SELECT COUNT(*) FROM inv_stock_movement m JOIN inv_document_line l ON l.id=m.document_line_id JOIN inv_document d ON d.id=l.document_id WHERE d.document_date BETWEEN ? AND ? AND d.status IN ('POSTED','CANCELLED')"+productFilter,Long.class,countArgs);
        String sql="WITH selected AS (SELECT m.id,m.product_id,m.action,m.quantity_delta,m.value_delta,d.document_date,d.id AS document_id,d.document_no,d.type,p.sku,p.name FROM inv_stock_movement m JOIN inv_document_line l ON l.id=m.document_line_id JOIN inv_document d ON d.id=l.document_id JOIN inv_product p ON p.id=m.product_id WHERE d.document_date BETWEEN ? AND ? AND d.status IN ('POSTED','CANCELLED')"+productFilter+") SELECT s.*,COALESCE((SELECT SUM(m2.quantity_delta) FROM inv_stock_movement m2 JOIN inv_document_line l2 ON l2.id=m2.document_line_id JOIN inv_document d2 ON d2.id=l2.document_id WHERE m2.product_id=s.product_id AND d2.document_date<=s.document_date AND (d2.document_date<s.document_date OR m2.id<=s.id)),0) AS running_quantity,COALESCE((SELECT SUM(m2.value_delta) FROM inv_stock_movement m2 JOIN inv_document_line l2 ON l2.id=m2.document_line_id JOIN inv_document d2 ON d2.id=l2.document_id WHERE m2.product_id=s.product_id AND d2.document_date<=s.document_date AND (d2.document_date<s.document_date OR m2.id<=s.id)),0) AS running_value FROM selected s ORDER BY s.document_date,s.id LIMIT ? OFFSET ?";
        Object[] movementArgs=productId==null?new Object[]{from,to,size,(long)page*size}:new Object[]{from,to,productId,size,(long)page*size};
        List<StockMovementRow> rows=db.query(sql,(rs,n)->new StockMovementRow(rs.getLong("id"),rs.getDate("document_date").toLocalDate(),rs.getLong("document_id"),rs.getString("document_no"),rs.getString("type"),rs.getLong("product_id"),rs.getString("sku"),rs.getString("name"),rs.getString("action"),rs.getBigDecimal("quantity_delta"),rs.getBigDecimal("value_delta"),rs.getBigDecimal("running_quantity"),rs.getBigDecimal("running_value")),movementArgs);
        return new Page<>(page,size,total==null?0:total,rows);
    }

    private static Long nullableLong(java.sql.ResultSet rs,String column) throws java.sql.SQLException { long v=rs.getLong(column); return rs.wasNull()?null:v; }
}
