package com.psi.Bijuli_Workspace.inventory;

import static com.psi.Bijuli_Workspace.inventory.InventoryDtos.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private final JdbcTemplate db;
    private final InventoryNumberGenerator numbers;

    public InventoryService(JdbcTemplate db, InventoryNumberGenerator numbers) {
        this.db = db;
        this.numbers = numbers;
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
    private static ResponseStatusException missing(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
    private static BigDecimal nonnegative(BigDecimal value, String field) {
        if (value == null || value.signum() < 0) throw bad(field + " must be zero or greater");
        return value;
    }
    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw bad(field + " is required");
        return value.trim();
    }
    private static void length(String value, int max, String field) {
        if (value != null && value.length() > max) throw bad(field + " is too long");
    }
    private static int pageSize(Integer limit) {
        if (limit == null) return 50;
        if (limit < 1 || limit > 200) throw bad("limit must be between 1 and 200");
        return limit;
    }
    private Long id(String sql, Object... args) { return db.queryForObject(sql, Long.class, args); }
    private static Long longOrNull(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    // Catalogue
    @Transactional
    public PartyView createParty(PartyRequest request) { return saveParty(null, request); }
    @Transactional
    public PartyView updateParty(long partyId, PartyRequest request) { return saveParty(partyId, request); }
    private PartyView saveParty(Long partyId, PartyRequest request) {
        String name = required(request.name(), "name");
        String kind = required(request.kind(), "kind").toUpperCase();
        if (!Set.of("BUYER", "SUPPLIER", "BOTH").contains(kind)) throw bad("Invalid party kind");
        length(name, 255, "name");
        if (partyId == null) {
            partyId = id("INSERT INTO inv_party(code,name,kind,phone,pan,address,active) VALUES (?,?,?,?,?,?,?) RETURNING id",
                    "AUTO-" + java.util.UUID.randomUUID(), name, kind, request.phone(), request.pan(), request.address(), request.active() == null || request.active());
            db.update("UPDATE inv_party SET code=? WHERE id=?", numbers.party(), partyId);
        } else {
            String code = getParty(partyId).code();
            if (kind.equals("BUYER") && Boolean.TRUE.equals(db.queryForObject(
                    "SELECT EXISTS(SELECT 1 FROM inv_document WHERE party_id=? AND type IN ('PURCHASE','PURCHASE_RETURN'))",
                    Boolean.class, partyId))) throw conflict("Party has supplier documents; keep SUPPLIER or BOTH");
            if (kind.equals("SUPPLIER") && Boolean.TRUE.equals(db.queryForObject(
                    "SELECT EXISTS(SELECT 1 FROM inv_document WHERE party_id=? AND type IN ('SALE','SALE_RETURN'))",
                    Boolean.class, partyId))) throw conflict("Party has buyer documents; keep BUYER or BOTH");
            if (db.update("UPDATE inv_party SET code=?,name=?,kind=?,phone=?,pan=?,address=?,active=? WHERE id=?",
                    code, name, kind, request.phone(), request.pan(), request.address(), request.active() == null || request.active(), partyId) == 0)
                throw missing("Party not found");
        }
        return getParty(partyId);
    }
    @Transactional(readOnly = true)
    public PartyView getParty(long partyId) {
        return db.query("SELECT * FROM inv_party WHERE id=?", (rs, n) -> new PartyView(rs.getLong("id"),
                rs.getString("code"), rs.getString("name"), rs.getString("kind"), rs.getString("phone"),
                rs.getString("pan"), rs.getString("address"), rs.getBoolean("active")), partyId)
                .stream().findFirst().orElseThrow(() -> missing("Party not found"));
    }
    @Transactional(readOnly = true)
    public List<PartyView> listParties() {
        return db.query("SELECT * FROM inv_party ORDER BY name,id", (rs, n) -> new PartyView(rs.getLong("id"),
                rs.getString("code"), rs.getString("name"), rs.getString("kind"), rs.getString("phone"),
                rs.getString("pan"), rs.getString("address"), rs.getBoolean("active")));
    }

    @Transactional
    public ProductView createProduct(ProductRequest request) { return saveProduct(null, request); }
    @Transactional
    public ProductView updateProduct(long productId, ProductRequest request) { return saveProduct(productId, request); }
    private ProductView saveProduct(Long productId, ProductRequest request) {
        String name = required(request.name(), "name");
        String unit = required(request.unit(), "unit");
        length(name, 255, "name"); length(unit, 30, "unit");
        BigDecimal price = money(nonnegative(request.salePrice(), "salePrice"));
        if (productId == null) {
            productId = id("INSERT INTO inv_product(sku,name,unit,sale_price,active) VALUES (?,?,?,?,?) RETURNING id",
                    "AUTO-" + java.util.UUID.randomUUID(), name, unit, price, request.active() == null || request.active());
            db.update("UPDATE inv_product SET sku=? WHERE id=?", numbers.product(), productId);
            db.update("INSERT INTO inv_stock_balance(product_id) VALUES (?)", productId);
        } else {
            String sku = getProduct(productId).sku();
            if (db.update("UPDATE inv_product SET sku=?,name=?,unit=?,sale_price=?,active=? WHERE id=?",
                    sku, name, unit, price, request.active() == null || request.active(), productId) == 0)
                throw missing("Product not found");
        }
        return getProduct(productId);
    }
    @Transactional(readOnly = true)
    public ProductView getProduct(long productId) {
        return db.query("SELECT p.*,b.quantity,b.stock_value FROM inv_product p JOIN inv_stock_balance b ON b.product_id=p.id WHERE p.id=?",
                (rs, n) -> product(rs), productId).stream().findFirst().orElseThrow(() -> missing("Product not found"));
    }
    @Transactional(readOnly = true)
    public List<ProductView> listProducts() {
        return db.query("SELECT p.*,b.quantity,b.stock_value FROM inv_product p JOIN inv_stock_balance b ON b.product_id=p.id ORDER BY p.name,p.id",
                (rs, n) -> product(rs));
    }
    private ProductView product(ResultSet rs) throws SQLException {
        return new ProductView(rs.getLong("id"), rs.getString("sku"), rs.getString("name"), rs.getString("unit"),
                rs.getBigDecimal("sale_price"), rs.getBoolean("active"), rs.getBigDecimal("quantity"), rs.getBigDecimal("stock_value"));
    }

    private record Owner(Long customerId, Long partyId, String code, String name) {}
    private Owner owner(String type, Long customerId, Long partyId) {
        return owner(type, customerId, partyId, true);
    }
    private Owner owner(String type, Long customerId, Long partyId, boolean requireActive) {
        boolean sale = type.startsWith("SALE");
        if (sale && (customerId == null) == (partyId == null)) throw bad("Choose exactly one buyer: customerId or partyId");
        if (!sale && (customerId != null || partyId == null)) throw bad("Purchase requires supplier partyId");
        if (customerId != null) {
            return db.query("SELECT COALESCE(customer_no,id::text) AS code,"
                    + " COALESCE(NULLIF(customers_name_english,''),NULLIF(customers_name_nepali,''),customer_no,id::text) AS name,"
                    + " active FROM customer WHERE id=?",
                    (rs, n) -> {
                        if (requireActive && !rs.getBoolean("active")) throw bad("Customer is inactive");
                        return new Owner(customerId, null, rs.getString(1), rs.getString(2));
                    }, customerId).stream().findFirst().orElseThrow(() -> missing("Customer not found"));
        }
        PartyView party = getParty(partyId);
        if (requireActive && !party.active()) throw bad("Party is inactive");
        if (sale && party.kind().equals("SUPPLIER")) throw bad("Party cannot buy products");
        if (!sale && party.kind().equals("BUYER")) throw bad("Party cannot supply products");
        return new Owner(null, partyId, party.code(), party.name());
    }

    private static String documentType(String raw) {
        String type = required(raw, "type").toUpperCase();
        if (!Set.of("OPENING", "SALE", "PURCHASE", "SALE_RETURN", "PURCHASE_RETURN").contains(type)) throw bad("Invalid document type");
        return type;
    }
    private record Doc(long id, String type, String status, Long customerId, Long partyId,
            Long originalId, BigDecimal total) {}
    private Doc doc(long documentId, boolean lock) {
        String sql = "SELECT id,type,status,customer_id,party_id,original_document_id,grand_total FROM inv_document WHERE id=?"
                + (lock ? " FOR UPDATE" : "");
        return db.query(sql, (rs, n) -> new Doc(rs.getLong(1), rs.getString(2), rs.getString(3),
                longOrNull(rs, "customer_id"), longOrNull(rs, "party_id"), longOrNull(rs, "original_document_id"),
                rs.getBigDecimal("grand_total")), documentId).stream().findFirst()
                .orElseThrow(() -> missing("Inventory document not found"));
    }
    private static boolean sameOwner(Doc doc, Owner owner) {
        return java.util.Objects.equals(doc.customerId(), owner.customerId())
                && java.util.Objects.equals(doc.partyId(), owner.partyId());
    }
    private static String originalType(String type) { return type.equals("SALE_RETURN") ? "SALE" : "PURCHASE"; }

    @Transactional
    public DocumentView createDocument(DocumentRequest request) { return saveDocument(null, request); }
    @Transactional
    public DocumentView updateDocument(long documentId, DocumentRequest request) { return saveDocument(documentId, request); }
    private DocumentView saveDocument(Long documentId, DocumentRequest request) {
        String type = documentType(request.type());
        if (request.documentDate() == null) throw bad("documentDate is required");
        if (request.lines() == null || request.lines().isEmpty()) throw bad("At least one line is required");
        Owner owner;
        if (type.equals("OPENING")) {
            if (request.customerId() != null || request.partyId() != null) throw bad("Opening stock has no buyer or supplier");
            owner = new Owner(null, null, "OPENING", "Opening stock");
        } else owner = owner(type, request.customerId(), request.partyId(), !type.endsWith("RETURN"));
        if (documentId != null) {
            Doc existing = doc(documentId, true);
            if (!existing.status().equals("DRAFT")) throw conflict("Only draft documents can be edited");
        }
        Doc original = null;
        if (type.endsWith("RETURN")) {
            if (request.originalDocumentId() == null) throw bad("Return requires originalDocumentId");
            original = doc(request.originalDocumentId(), true);
            if (!original.type().equals(originalType(type)) || !original.status().equals("POSTED") || !sameOwner(original, owner))
                throw bad("Return must reference a posted document for the same buyer or supplier");
        } else if (request.originalDocumentId() != null) throw bad("Only returns can have originalDocumentId");

        if (documentId == null) {
            documentId = id("INSERT INTO inv_document(type,document_date,customer_id,party_id,counterparty_code,counterparty_name,original_document_id,remarks)"
                    + " VALUES (?,?,?,?,?,?,?,?) RETURNING id", type, request.documentDate(), owner.customerId(),
                    owner.partyId(), owner.code(), owner.name(), request.originalDocumentId(), request.remarks());
            db.update("UPDATE inv_document SET document_no=? WHERE id=?", numbers.document(type), documentId);
        } else {
            db.update("DELETE FROM inv_document_line WHERE document_id=?", documentId);
            db.update("UPDATE inv_document SET type=?,document_date=?,customer_id=?,party_id=?,counterparty_code=?,counterparty_name=?,"
                    + "original_document_id=?,remarks=? WHERE id=?", type, request.documentDate(), owner.customerId(),
                    owner.partyId(), owner.code(), owner.name(), request.originalDocumentId(), request.remarks(), documentId);
        }
        BigDecimal subtotal = ZERO, discountTotal = ZERO, taxTotal = ZERO, grandTotal = ZERO;
        for (LineRequest input : request.lines()) {
            if (input == null || input.productId() == null || input.quantity() == null || input.quantity().signum() <= 0)
                throw bad("Every line requires productId and positive quantity");
            if (input.quantity().stripTrailingZeros().scale() > 3)
                throw bad("Quantity supports at most 3 decimal places");
            BigDecimal qty = input.quantity().setScale(3, RoundingMode.UNNECESSARY);
            ProductView product = getProduct(input.productId());
            if (original == null && !product.active()) throw bad("Product is inactive: " + product.sku());
            BigDecimal price, discount, rate;
            Long originalLineId = null;
            String skuSnapshot = product.sku(), nameSnapshot = product.name(), unitSnapshot = product.unit();
            if (original != null) {
                if (input.originalLineId() == null) throw bad("Return line requires originalLineId");
                LineView source = getLine(input.originalLineId());
                if (!source.productId().equals(input.productId()) || !lineBelongs(source.id(), original.id()))
                    throw bad("Return line does not belong to original document");
                originalLineId = source.id();
                skuSnapshot = source.sku(); nameSnapshot = source.productName(); unitSnapshot = source.unit();
                price = source.unitPrice();
                rate = source.taxRate();
                discount = money(source.discount().multiply(qty).divide(source.quantity(), 6, RoundingMode.HALF_UP));
            } else {
                if (input.originalLineId() != null) throw bad("Original line is only for returns");
                price = input.unitPrice() == null && type.equals("SALE") ? product.salePrice() : input.unitPrice();
                price = money(nonnegative(price, "unitPrice"));
                discount = money(nonnegative(input.discount() == null ? ZERO : input.discount(), "discount"));
                rate = nonnegative(input.taxRate() == null ? ZERO : input.taxRate(), "taxRate");
                if (rate.compareTo(BigDecimal.valueOf(100)) > 0 || rate.stripTrailingZeros().scale() > 4)
                    throw bad("taxRate must be between 0 and 100 with at most 4 decimals");
                if (type.equals("OPENING") && rate.signum() != 0) throw bad("Opening stock cannot have tax");
            }
            BigDecimal gross = money(qty.multiply(price));
            if (discount.compareTo(gross) > 0) throw bad("Discount exceeds line amount");
            BigDecimal net = gross.subtract(discount);
            BigDecimal tax = money(net.multiply(rate).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            BigDecimal total = net.add(tax);
            db.update("INSERT INTO inv_document_line(document_id,product_id,sku_snapshot,product_name_snapshot,unit_snapshot,original_line_id,quantity,unit_price,discount,tax_rate,line_total)"
                    + " VALUES (?,?,?,?,?,?,?,?,?,?,?)", documentId, product.id(), skuSnapshot, nameSnapshot,
                    unitSnapshot, originalLineId, qty, price, discount, rate, total);
            subtotal = subtotal.add(gross); discountTotal = discountTotal.add(discount);
            taxTotal = taxTotal.add(tax); grandTotal = grandTotal.add(total);
        }
        if (grandTotal.signum() <= 0) throw bad("Document total must be positive");
        db.update("UPDATE inv_document SET subtotal=?,discount_total=?,tax_total=?,grand_total=? WHERE id=?",
                subtotal, discountTotal, taxTotal, grandTotal, documentId);
        return getDocument(documentId);
    }

    private boolean lineBelongs(long lineId, long documentId) {
        return Boolean.TRUE.equals(db.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM inv_document_line WHERE id=? AND document_id=?)", Boolean.class,
                lineId, documentId));
    }
    private LineView getLine(long lineId) {
        return db.query("SELECT * FROM inv_document_line WHERE id=?", (rs, n) -> mapLine(rs), lineId)
                .stream().findFirst().orElseThrow(() -> missing("Document line not found"));
    }
    private LineView mapLine(ResultSet rs) throws SQLException {
        return new LineView(rs.getLong("id"), rs.getLong("product_id"), rs.getString("sku_snapshot"),
                rs.getString("product_name_snapshot"), rs.getString("unit_snapshot"), longOrNull(rs, "original_line_id"),
                rs.getBigDecimal("quantity"), rs.getBigDecimal("unit_price"), rs.getBigDecimal("discount"),
                rs.getBigDecimal("tax_rate"), rs.getBigDecimal("line_total"), rs.getBigDecimal("cost_amount"));
    }
    @Transactional(readOnly = true)
    public DocumentView getDocument(long documentId) {
        return db.query("SELECT * FROM inv_document WHERE id=?", (rs, n) -> mapDocument(rs), documentId)
                .stream().findFirst().orElseThrow(() -> missing("Inventory document not found"));
    }
    @Transactional(readOnly = true)
    public List<DocumentView> listDocuments(String type, String status, Long customerId, Long partyId,
            Long beforeId, Integer limit) {
        String sql = "SELECT * FROM inv_document WHERE (CAST(? AS varchar) IS NULL OR type=?)"
                + " AND (CAST(? AS varchar) IS NULL OR status=?)"
                + " AND (CAST(? AS bigint) IS NULL OR customer_id=?)"
                + " AND (CAST(? AS bigint) IS NULL OR party_id=?)"
                + " AND (CAST(? AS bigint) IS NULL OR id<?) ORDER BY id DESC LIMIT ?";
        return db.query(sql, (rs, n) -> mapDocument(rs), type, type, status, status,
                customerId, customerId, partyId, partyId, beforeId, beforeId, pageSize(limit));
    }
    private DocumentView mapDocument(ResultSet rs) throws SQLException {
        long documentId = rs.getLong("id");
        String type = rs.getString("type");
        List<LineView> lines = db.query("SELECT * FROM inv_document_line WHERE document_id=? ORDER BY id",
                (line, n) -> mapLine(line), documentId);
        BigDecimal outstanding = type.equals("SALE") || type.equals("PURCHASE")
                ? outstanding(documentId, rs.getBigDecimal("grand_total"), type, rs.getString("status")) : ZERO;
        return new DocumentView(documentId, rs.getString("document_no"), type, rs.getString("status"),
                rs.getDate("document_date").toLocalDate(), longOrNull(rs, "customer_id"),
                longOrNull(rs, "party_id"), rs.getString("counterparty_code"), rs.getString("counterparty_name"),
                longOrNull(rs, "original_document_id"), rs.getString("remarks"), rs.getBigDecimal("subtotal"),
                rs.getBigDecimal("discount_total"), rs.getBigDecimal("tax_total"), rs.getBigDecimal("grand_total"),
                outstanding, rs.getTimestamp("posted_at") == null ? null : rs.getTimestamp("posted_at").toLocalDateTime(), lines);
    }
    private BigDecimal outstanding(long documentId, BigDecimal total, String type, String status) {
        if (!status.equals("POSTED")) return ZERO;
        BigDecimal allocated = db.queryForObject("SELECT COALESCE(SUM(a.amount),0) FROM inv_payment_allocation a"
                + " JOIN inv_payment p ON p.id=a.payment_id WHERE a.document_id=? AND p.status='POSTED'",
                BigDecimal.class, documentId);
        BigDecimal returned = db.queryForObject("SELECT COALESCE(SUM(grand_total),0) FROM inv_document"
                + " WHERE original_document_id=? AND status='POSTED' AND type=?", BigDecimal.class,
                documentId, type.equals("SALE") ? "SALE_RETURN" : "PURCHASE_RETURN");
        return total.subtract(allocated).subtract(returned).max(ZERO);
    }

    private record Position(BigDecimal quantity, BigDecimal value) {}
    private Position lockPosition(long productId) {
        db.update("INSERT INTO inv_stock_balance(product_id) VALUES (?) ON CONFLICT DO NOTHING", productId);
        return db.queryForObject("SELECT quantity,stock_value FROM inv_stock_balance WHERE product_id=? FOR UPDATE",
                (rs, n) -> new Position(rs.getBigDecimal(1), rs.getBigDecimal(2)), productId);
    }
    private static BigDecimal costToRemove(Position stock, BigDecimal qty) {
        BigDecimal available = stock.quantity().max(BigDecimal.ZERO);
        if (available.signum() == 0) return ZERO;
        if (qty.compareTo(available) >= 0) return stock.value();
        return money(stock.value().multiply(qty).divide(available, 8, RoundingMode.HALF_UP));
    }
    private void stockChange(long lineId, long productId, String action, BigDecimal qtyDelta, BigDecimal valueDelta,
            Position current) {
        BigDecimal newQty = current.quantity().add(qtyDelta);
        BigDecimal newValue = current.value().add(valueDelta);
        if (newValue.signum() < 0) throw conflict("Stock value cannot be negative");
        if (newQty.signum() <= 0 && newValue.signum() != 0)
            throw conflict("Stock value must be zero when stock quantity is zero or negative");
        db.update("UPDATE inv_stock_balance SET quantity=?,stock_value=? WHERE product_id=?", newQty, newValue, productId);
        db.update("INSERT INTO inv_stock_movement(document_line_id,product_id,action,quantity_delta,value_delta) VALUES (?,?,?,?,?)",
                lineId, productId, action, qtyDelta, valueDelta);
    }
    @Transactional
    public DocumentView postDocument(long documentId) {
        Doc document = doc(documentId, true);
        if (!document.status().equals("DRAFT")) throw conflict("Only draft documents can be posted");
        List<LineView> lines = db.query("SELECT * FROM inv_document_line WHERE document_id=? ORDER BY product_id,id",
                (rs, n) -> mapLine(rs), documentId);
        if (lines.isEmpty()) throw bad("Document has no lines");
        if (document.originalId() != null) {
            Doc original = doc(document.originalId(), true);
            if (!original.status().equals("POSTED")) throw conflict("Original document is not posted");
            Map<Long, BigDecimal> returningNow = new HashMap<>();
            for (LineView line : lines) returningNow.merge(line.originalLineId(), line.quantity(), BigDecimal::add);
            for (Map.Entry<Long, BigDecimal> requested : returningNow.entrySet()) {
                BigDecimal returned = db.queryForObject("SELECT COALESCE(SUM(rl.quantity),0) FROM inv_document_line rl"
                        + " JOIN inv_document rd ON rd.id=rl.document_id WHERE rl.original_line_id=?"
                        + " AND rd.status='POSTED'", BigDecimal.class, requested.getKey());
                LineView originalLine = getLine(requested.getKey());
                if (returned.add(requested.getValue()).compareTo(originalLine.quantity()) > 0)
                    throw conflict("Return quantity exceeds original line quantity");
            }
        }
        // Lock all product positions in a stable order before changing any of them.
        Map<Long, Position> positions = new HashMap<>();
        lines.stream().map(LineView::productId).distinct().sorted().forEach(pid -> positions.put(pid, lockPosition(pid)));
        for (LineView line : lines) {
            Position current = positions.get(line.productId());
            BigDecimal qty = line.quantity();
            BigDecimal net = money(line.quantity().multiply(line.unitPrice()).subtract(line.discount()));
            BigDecimal cost;
            BigDecimal qtyDelta;
            BigDecimal valueDelta;
            switch (document.type()) {
                case "OPENING", "PURCHASE" -> {
                    cost = net;
                    qtyDelta = qty;
                    if (document.type().equals("PURCHASE") && current.quantity().signum() < 0) {
                        BigDecimal deficit = current.quantity().negate();
                        BigDecimal remaining = qty.subtract(deficit).max(BigDecimal.ZERO);
                        valueDelta = money(net.multiply(remaining).divide(qty, 8, RoundingMode.HALF_UP));
                    } else valueDelta = cost;
                }
                case "SALE" -> { cost = costToRemove(current, qty); qtyDelta = qty.negate(); valueDelta = cost.negate(); }
                case "SALE_RETURN" -> {
                    LineView source = getLine(line.originalLineId());
                    cost = money(source.costAmount().multiply(qty).divide(source.quantity(), 8, RoundingMode.HALF_UP));
                    qtyDelta = qty; valueDelta = cost;
                }
                case "PURCHASE_RETURN" -> {
                    cost = costToRemove(current, qty); qtyDelta = qty.negate(); valueDelta = cost.negate();
                }
                default -> throw bad("Invalid document type");
            }
            stockChange(line.id(), line.productId(), "POST", qtyDelta, valueDelta, current);
            positions.put(line.productId(), new Position(current.quantity().add(qtyDelta),
                    current.value().add(valueDelta)));
            db.update("UPDATE inv_document_line SET cost_amount=? WHERE id=?", cost, line.id());
        }
        if (!document.type().equals("OPENING")) {
            boolean buyer = document.type().startsWith("SALE");
            boolean debit = document.type().equals("SALE") || document.type().equals("PURCHASE_RETURN");
            lockAccountOwner(document.customerId(), document.partyId());
            balanceEntry(buyer ? "BUYER" : "SUPPLIER", document.customerId(), document.partyId(), document.id(), null,
                    "POST", debit ? document.total() : ZERO, debit ? ZERO : document.total());
        }
        db.update("UPDATE inv_document SET status='POSTED',posted_at=now() WHERE id=?", documentId);
        return getDocument(documentId);
    }

    @Transactional
    public PostedAndPaidView postAndPay(long documentId, ImmediatePaymentRequest request) {
        Doc draft = doc(documentId, true);
        if (!draft.type().equals("SALE") && !draft.type().equals("PURCHASE"))
            throw bad("Immediate payment is only available for sales and purchases");
        DocumentView posted = postDocument(documentId);
        String paymentType = draft.type().equals("SALE") ? "BUYER_RECEIPT" : "SUPPLIER_PAYMENT";
        PaymentRequest payment = new PaymentRequest("document-" + documentId + "-payment", paymentType,
                posted.documentDate(), posted.customerId(),
                posted.partyId(), posted.grandTotal(), request.method(), request.reference(), null,
                List.of(new AllocationRequest(posted.id(), posted.grandTotal())));
        PaymentView paid = createPayment(payment);
        return new PostedAndPaidView(getDocument(documentId), paid);
    }

    @Transactional
    public DocumentView cancelDocument(long documentId) {
        Doc document = doc(documentId, true);
        if (document.status().equals("CANCELLED")) throw conflict("Document already cancelled");
        if (document.status().equals("DRAFT")) {
            db.update("UPDATE inv_document SET status='CANCELLED',cancelled_at=now() WHERE id=?", documentId);
            return getDocument(documentId);
        }
        Long returns = db.queryForObject("SELECT COUNT(*) FROM inv_document WHERE original_document_id=? AND status='POSTED'",
                Long.class, documentId);
        if (returns != null && returns > 0) throw conflict("Cancel posted returns first");
        Long allocations = db.queryForObject("SELECT COUNT(*) FROM inv_payment_allocation a JOIN inv_payment p ON p.id=a.payment_id"
                + " WHERE a.document_id=? AND p.status='POSTED'", Long.class, documentId);
        if (allocations != null && allocations > 0) throw conflict("Cancel allocated payments first");
        List<StockMovementView> movements = db.query("SELECT m.* FROM inv_stock_movement m"
                + " JOIN inv_document_line l ON l.id=m.document_line_id WHERE l.document_id=? AND m.action='POST'"
                + " ORDER BY m.product_id,m.id", (rs, n) -> mapMovement(rs), documentId);
        Map<Long, Position> positions = new HashMap<>();
        movements.stream().map(StockMovementView::productId).distinct().sorted()
                .forEach(pid -> positions.put(pid, lockPosition(pid)));
        for (StockMovementView movement : movements) {
            Position current = positions.get(movement.productId());
            BigDecimal qtyDelta = movement.quantityDelta().negate();
            BigDecimal valueDelta = movement.valueDelta().negate();
            stockChange(movement.documentLineId(), movement.productId(), "REVERSAL", qtyDelta, valueDelta, current);
            positions.put(movement.productId(), new Position(current.quantity().add(qtyDelta), current.value().add(valueDelta)));
        }
        if (!document.type().equals("OPENING")) {
            LedgerView entry = db.query("SELECT * FROM inv_balance_entry WHERE document_id=? AND action='POST'",
                    (rs, n) -> mapLedger(rs), documentId).getFirst();
            lockAccountOwner(entry.customerId(), entry.partyId());
            balanceEntry(entry.accountType(), entry.customerId(), entry.partyId(), documentId, null, "REVERSAL",
                    entry.credit(), entry.debit());
        }
        db.update("UPDATE inv_document SET status='CANCELLED',cancelled_at=now() WHERE id=?", documentId);
        return getDocument(documentId);
    }

    private void balanceEntry(String accountType, Long customerId, Long partyId, Long documentId, Long paymentId,
            String action, BigDecimal debit, BigDecimal credit) {
        db.update("INSERT INTO inv_balance_entry(account_type,customer_id,party_id,document_id,payment_id,action,debit,credit)"
                + " VALUES (?,?,?,?,?,?,?,?)", accountType, customerId, partyId, documentId, paymentId,
                action, debit, credit);
    }
    private void lockAccountOwner(Long customerId, Long partyId) {
        if (customerId != null)
            db.queryForObject("SELECT id FROM customer WHERE id=? FOR UPDATE", Long.class, customerId);
        else db.queryForObject("SELECT id FROM inv_party WHERE id=? FOR UPDATE", Long.class, partyId);
    }
    private LedgerView mapLedger(ResultSet rs) throws SQLException {
        return new LedgerView(rs.getLong("id"), rs.getString("account_type"), longOrNull(rs, "customer_id"),
                longOrNull(rs, "party_id"), longOrNull(rs, "document_id"), longOrNull(rs, "payment_id"),
                rs.getString("action"), rs.getBigDecimal("debit"), rs.getBigDecimal("credit"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }
    private StockMovementView mapMovement(ResultSet rs) throws SQLException {
        return new StockMovementView(rs.getLong("id"), rs.getLong("document_line_id"), rs.getLong("product_id"),
                rs.getString("action"), rs.getBigDecimal("quantity_delta"), rs.getBigDecimal("value_delta"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }
    @Transactional(readOnly = true)
    public BalanceView buyerBalance(Long customerId, Long partyId) {
        if ((customerId == null) == (partyId == null)) throw bad("Choose exactly one buyer");
        if (customerId != null) {
            Long exists = db.queryForObject("SELECT COUNT(*) FROM customer WHERE id=?", Long.class, customerId);
            if (exists == 0) throw missing("Customer not found");
        } else getParty(partyId);
        BigDecimal balance = balance("BUYER", customerId, partyId);
        return new BalanceView("BUYER", customerId, partyId, balance);
    }
    @Transactional(readOnly = true)
    public BalanceView supplierBalance(long partyId) {
        getParty(partyId);
        return new BalanceView("SUPPLIER", null, partyId, balance("SUPPLIER", null, partyId));
    }
    private BigDecimal balance(String accountType, Long customerId, Long partyId) {
        String identity = customerId != null ? "customer_id" : "party_id";
        BigDecimal raw = db.queryForObject("SELECT COALESCE(SUM(debit-credit),0) FROM inv_balance_entry"
                + " WHERE account_type=? AND " + identity + "=?", BigDecimal.class, accountType,
                customerId != null ? customerId : partyId);
        return accountType.equals("BUYER") ? raw : raw.negate();
    }
    @Transactional(readOnly = true)
    public List<LedgerView> buyerLedger(Long customerId, Long partyId, Long beforeId, Integer limit) {
        buyerBalance(customerId, partyId);
        return ledger("BUYER", customerId, partyId, beforeId, limit);
    }
    @Transactional(readOnly = true)
    public List<LedgerView> supplierLedger(long partyId, Long beforeId, Integer limit) {
        supplierBalance(partyId);
        return ledger("SUPPLIER", null, partyId, beforeId, limit);
    }
    private List<LedgerView> ledger(String type, Long customerId, Long partyId, Long beforeId, Integer limit) {
        String identity = customerId != null ? "customer_id" : "party_id";
        return db.query("SELECT * FROM inv_balance_entry WHERE account_type=? AND " + identity
                + "=? AND (CAST(? AS bigint) IS NULL OR id<?) ORDER BY id DESC LIMIT ?",
                (rs, n) -> mapLedger(rs), type, customerId != null ? customerId : partyId,
                beforeId, beforeId, pageSize(limit));
    }
    @Transactional(readOnly = true)
    public List<StockMovementView> productMovements(long productId, Long beforeId, Integer limit) {
        getProduct(productId);
        return db.query("SELECT * FROM inv_stock_movement WHERE product_id=?"
                + " AND (CAST(? AS bigint) IS NULL OR id<?) ORDER BY id DESC LIMIT ?",
                (rs, n) -> mapMovement(rs), productId, beforeId, beforeId, pageSize(limit));
    }

    private static String paymentType(String raw) {
        String type = required(raw, "type").toUpperCase();
        if (!Set.of("BUYER_RECEIPT", "SUPPLIER_PAYMENT", "BUYER_REFUND", "SUPPLIER_REFUND").contains(type))
            throw bad("Invalid payment type");
        return type;
    }
    private record Pay(long id, String type, String status, Long customerId, Long partyId, BigDecimal amount) {}
    private Pay pay(long paymentId, boolean lock) {
        return db.query("SELECT id,type,status,customer_id,party_id,amount FROM inv_payment WHERE id=?"
                + (lock ? " FOR UPDATE" : ""), (rs, n) -> new Pay(rs.getLong("id"), rs.getString("type"),
                rs.getString("status"), longOrNull(rs, "customer_id"), longOrNull(rs, "party_id"),
                rs.getBigDecimal("amount")), paymentId).stream().findFirst()
                .orElseThrow(() -> missing("Inventory payment not found"));
    }
    @Transactional
    public PaymentView createPayment(PaymentRequest request) {
        String requestId = required(request.clientRequestId(), "clientRequestId");
        length(requestId, 100, "clientRequestId");
        List<Long> previousIds = db.query("SELECT id FROM inv_payment WHERE client_request_id=?",
                (rs, n) -> rs.getLong(1), requestId);
        if (!previousIds.isEmpty()) {
            PaymentView previous = getPayment(previousIds.getFirst());
            boolean same = previous.type().equalsIgnoreCase(request.type())
                    && java.util.Objects.equals(previous.customerId(), request.customerId())
                    && java.util.Objects.equals(previous.partyId(), request.partyId())
                    && java.util.Objects.equals(previous.paymentDate(), request.paymentDate())
                    && request.amount() != null && previous.amount().compareTo(money(request.amount())) == 0
                    && java.util.Objects.equals(previous.method(), request.method())
                    && java.util.Objects.equals(previous.reference(), request.reference())
                    && java.util.Objects.equals(previous.remarks(), request.remarks());
            List<AllocationRequest> requestedAllocations = request.allocations() == null ? List.of() : request.allocations();
            if (same && previous.allocations().size() == requestedAllocations.size()) {
                Map<Long, BigDecimal> existing = new HashMap<>();
                Set<Long> suppliedIds = new HashSet<>();
                for (AllocationRequest allocation : previous.allocations()) existing.put(allocation.documentId(), allocation.amount());
                for (AllocationRequest allocation : requestedAllocations) {
                    if (allocation == null || allocation.documentId() == null || allocation.amount() == null
                            || !suppliedIds.add(allocation.documentId())
                            || !existing.containsKey(allocation.documentId())
                            || existing.get(allocation.documentId()).compareTo(money(allocation.amount())) != 0) same = false;
                }
            } else same = false;
            if (!same) throw conflict("clientRequestId already belongs to another payment request");
            return previous;
        }
        String type = paymentType(request.type());
        if (request.paymentDate() == null) throw bad("paymentDate is required");
        String method = required(request.method(), "method");
        length(method, 50, "method");
        BigDecimal amount = money(request.amount());
        if (amount.signum() <= 0) throw bad("amount must be positive");
        boolean buyer = type.startsWith("BUYER");
        boolean refund = type.endsWith("REFUND");
        Owner owner = owner(buyer ? "SALE" : "PURCHASE", request.customerId(), request.partyId(), false);
        List<AllocationRequest> allocations = request.allocations() == null ? List.of() : request.allocations();
        if (refund && !allocations.isEmpty()) throw bad("Refund cannot have invoice allocations");
        if (!refund && allocations.isEmpty()) throw bad("Payment needs invoice allocations");
        Set<Long> seen = new HashSet<>();
        BigDecimal allocationTotal = ZERO;
        List<AllocationRequest> sorted = new ArrayList<>(allocations);
        sorted.sort(java.util.Comparator.comparing(a -> a.documentId() == null ? -1L : a.documentId()));
        for (AllocationRequest allocation : sorted) {
            if (allocation == null || allocation.documentId() == null || allocation.amount() == null
                    || allocation.amount().signum() <= 0) throw bad("Allocation requires documentId and positive amount");
            if (!seen.add(allocation.documentId())) throw bad("Duplicate allocation document");
            Doc document = doc(allocation.documentId(), true);
            if (!document.status().equals("POSTED") || !document.type().equals(buyer ? "SALE" : "PURCHASE")
                    || !sameOwner(document, owner)) throw bad("Allocation does not match a posted invoice for this account");
            if (money(allocation.amount()).compareTo(outstanding(document.id(), document.total(), document.type(), document.status())) > 0)
                throw conflict("Allocation exceeds invoice outstanding amount");
            allocationTotal = allocationTotal.add(money(allocation.amount()));
        }
        if (!refund && allocationTotal.compareTo(amount) != 0) throw bad("Allocations must add up to payment amount");
        lockAccountOwner(owner.customerId(), owner.partyId());
        BigDecimal currentBalance = balance(buyer ? "BUYER" : "SUPPLIER", owner.customerId(), owner.partyId());
        if (refund && currentBalance.negate().compareTo(amount) < 0) throw conflict("Refund exceeds account credit");
        if (!refund && currentBalance.compareTo(amount) < 0) throw conflict("Payment exceeds account balance");
        long paymentId = id("INSERT INTO inv_payment(client_request_id,type,customer_id,party_id,payment_date,amount,method,reference,remarks)"
                + " VALUES (?,?,?,?,?,?,?,?,?) RETURNING id", requestId, type, owner.customerId(), owner.partyId(),
                request.paymentDate(), amount, method, request.reference(), request.remarks());
        db.update("UPDATE inv_payment SET payment_no=? WHERE id=?", numbers.payment(type), paymentId);
        for (AllocationRequest allocation : sorted) db.update("INSERT INTO inv_payment_allocation(payment_id,document_id,amount) VALUES (?,?,?)",
                paymentId, allocation.documentId(), money(allocation.amount()));
        boolean debit = type.equals("SUPPLIER_PAYMENT") || type.equals("BUYER_REFUND");
        balanceEntry(buyer ? "BUYER" : "SUPPLIER", owner.customerId(), owner.partyId(), null, paymentId,
                "POST", debit ? amount : ZERO, debit ? ZERO : amount);
        return getPayment(paymentId);
    }
    @Transactional(readOnly = true)
    public PaymentView getPayment(long paymentId) {
        return db.query("SELECT * FROM inv_payment WHERE id=?", (rs, n) -> mapPayment(rs), paymentId)
                .stream().findFirst().orElseThrow(() -> missing("Inventory payment not found"));
    }
    @Transactional(readOnly = true)
    public List<PaymentView> listPayments(Long customerId, Long partyId, Long beforeId, Integer limit) {
        return db.query("SELECT * FROM inv_payment WHERE (CAST(? AS bigint) IS NULL OR customer_id=?)"
                + " AND (CAST(? AS bigint) IS NULL OR party_id=?)"
                + " AND (CAST(? AS bigint) IS NULL OR id<?) ORDER BY id DESC LIMIT ?",
                (rs, n) -> mapPayment(rs), customerId, customerId, partyId, partyId,
                beforeId, beforeId, pageSize(limit));
    }
    private PaymentView mapPayment(ResultSet rs) throws SQLException {
        long paymentId = rs.getLong("id");
        List<AllocationRequest> allocations = db.query("SELECT document_id,amount FROM inv_payment_allocation WHERE payment_id=? ORDER BY id",
                (row, n) -> new AllocationRequest(row.getLong(1), row.getBigDecimal(2)), paymentId);
        return new PaymentView(paymentId, rs.getString("payment_no"), rs.getString("client_request_id"),
                rs.getString("type"), rs.getString("status"),
                rs.getDate("payment_date").toLocalDate(), longOrNull(rs, "customer_id"), longOrNull(rs, "party_id"),
                rs.getBigDecimal("amount"), rs.getString("method"), rs.getString("reference"), rs.getString("remarks"), allocations);
    }
    @Transactional
    public PaymentView cancelPayment(long paymentId) {
        Pay payment = pay(paymentId, true);
        if (!payment.status().equals("POSTED")) throw conflict("Payment already cancelled");
        List<Long> documentIds = db.query("SELECT document_id FROM inv_payment_allocation WHERE payment_id=? ORDER BY document_id",
                (rs, n) -> rs.getLong(1), paymentId);
        for (Long documentId : documentIds) doc(documentId, true);
        LedgerView entry = db.query("SELECT * FROM inv_balance_entry WHERE payment_id=? AND action='POST'",
                (rs, n) -> mapLedger(rs), paymentId).getFirst();
        lockAccountOwner(entry.customerId(), entry.partyId());
        balanceEntry(entry.accountType(), entry.customerId(), entry.partyId(), null, paymentId, "REVERSAL",
                entry.credit(), entry.debit());
        db.update("UPDATE inv_payment SET status='CANCELLED',cancelled_at=now() WHERE id=?", paymentId);
        return getPayment(paymentId);
    }
}
