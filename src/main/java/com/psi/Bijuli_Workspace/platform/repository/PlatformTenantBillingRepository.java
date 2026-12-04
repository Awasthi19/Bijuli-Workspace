package com.psi.Bijuli_Workspace.platform.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.config.PlatformProperties;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantChargeRequest;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantBillingAlert;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantBillingTotals;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantCharge;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantPayment;

@Repository
public class PlatformTenantBillingRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PlatformProperties platformProperties;

    public PlatformTenantBillingRepository(JdbcTemplate jdbcTemplate, PlatformProperties platformProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.platformProperties = platformProperties;
    }

    public List<PlatformTenantCharge> findCharges(String tenantIdentifier) {
        String sql = """
                SELECT *
                FROM %s.tenant_charges
                WHERE tenant_identifier = ?
                ORDER BY charge_date DESC, id DESC
                """.formatted(schema());
        return jdbcTemplate.query(sql, chargeRowMapper(), tenantIdentifier);
    }

    public List<PlatformTenantPayment> findPayments(String tenantIdentifier) {
        String sql = """
                SELECT id, tenant_identifier, amount, payment_date, description, reference, created_at
                FROM %s.tenant_payments
                WHERE tenant_identifier = ?
                ORDER BY payment_date DESC, id DESC
                """.formatted(schema());
        return jdbcTemplate.query(sql, paymentRowMapper(), tenantIdentifier);
    }

    public Optional<PlatformTenantCharge> findCharge(String tenantIdentifier, Long chargeId) {
        String sql = """
                SELECT *
                FROM %s.tenant_charges
                WHERE tenant_identifier = ? AND id = ?
                """.formatted(schema());
        return jdbcTemplate.query(sql, chargeRowMapper(), tenantIdentifier, chargeId).stream().findFirst();
    }

    public Optional<PlatformTenantPayment> findPayment(String tenantIdentifier, Long paymentId) {
        String sql = """
                SELECT id, tenant_identifier, amount, payment_date, description, reference, created_at
                FROM %s.tenant_payments
                WHERE tenant_identifier = ? AND id = ?
                """.formatted(schema());
        return jdbcTemplate.query(sql, paymentRowMapper(), tenantIdentifier, paymentId).stream().findFirst();
    }

    public void lockTenant(String identifier) {
        jdbcTemplate.queryForObject("SELECT identifier FROM " + schema()
                + ".tenants WHERE identifier = ? FOR UPDATE", String.class, identifier);
    }

    public void saveChargeDetails(String tenant, Long id, PlatformTenantChargeRequest request) {
        jdbcTemplate.update("UPDATE " + schema() + ".tenant_charges SET charge_type_id = ?, reference = ?,"
                + " from_month_bs = ?, to_month_bs = ?, monthly_rate = ? WHERE tenant_identifier = ? AND id = ?",
                request.getChargeTypeId(), request.getReference(), request.getFromMonthBs(),
                request.getToMonthBs(), request.getMonthlyRate(), tenant, id);
    }

    public Long insertCharge(String tenantIdentifier, String description, BigDecimal amount, LocalDate chargeDate) {
        String sql = """
                INSERT INTO %s.tenant_charges (tenant_identifier, description, amount, charge_date)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """.formatted(schema());
        return jdbcTemplate.queryForObject(sql, Long.class, tenantIdentifier, description, amount, chargeDate);
    }

    public Long insertPayment(String tenantIdentifier, BigDecimal amount, LocalDate paymentDate,
            String description, String reference) {
        String sql = """
                INSERT INTO %s.tenant_payments
                    (tenant_identifier, amount, payment_date, description, reference)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """.formatted(schema());
        return jdbcTemplate.queryForObject(sql, Long.class, tenantIdentifier, amount, paymentDate,
                description, reference);
    }

    public void updateCharge(String tenantIdentifier, Long chargeId, String description, BigDecimal amount,
            LocalDate chargeDate) {
        String sql = """
                UPDATE %s.tenant_charges
                SET description = ?, amount = ?, charge_date = ?
                WHERE tenant_identifier = ? AND id = ?
                """.formatted(schema());
        jdbcTemplate.update(sql, description, amount, chargeDate, tenantIdentifier, chargeId);
    }

    public void deleteCharge(String tenantIdentifier, Long chargeId) {
        String sql = """
                DELETE FROM %s.tenant_charges
                WHERE tenant_identifier = ? AND id = ?
                """.formatted(schema());
        jdbcTemplate.update(sql, tenantIdentifier, chargeId);
    }

    public void updatePayment(String tenantIdentifier, Long paymentId, BigDecimal amount,
            LocalDate paymentDate, String description, String reference) {
        String sql = """
                UPDATE %s.tenant_payments
                SET amount = ?, payment_date = ?, description = ?, reference = ?
                WHERE tenant_identifier = ? AND id = ?
                """.formatted(schema());
        jdbcTemplate.update(sql, amount, paymentDate, description, reference, tenantIdentifier, paymentId);
    }

    public void deletePayment(String tenantIdentifier, Long paymentId) {
        String sql = """
                DELETE FROM %s.tenant_payments
                WHERE tenant_identifier = ? AND id = ?
                """.formatted(schema());
        jdbcTemplate.update(sql, tenantIdentifier, paymentId);
    }

    public PlatformTenantBillingTotals findTotals(String tenantIdentifier) {
        String sql = """
                SELECT
                    COALESCE((SELECT SUM(amount) FROM %s.tenant_charges WHERE tenant_identifier = ?), 0) AS total_charges,
                    COALESCE((SELECT SUM(amount) FROM %s.tenant_payments WHERE tenant_identifier = ?), 0) AS total_payments,
                    COALESCE((SELECT SUM(amount) FROM %s.tenant_charges WHERE tenant_identifier = ?), 0)
                    - COALESCE((SELECT SUM(amount) FROM %s.tenant_payments WHERE tenant_identifier = ?), 0) AS balance
                """.formatted(schema(), schema(), schema(), schema());
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            PlatformTenantBillingTotals totals = new PlatformTenantBillingTotals();
            totals.setTotalCharges(rs.getBigDecimal("total_charges"));
            totals.setTotalPayments(rs.getBigDecimal("total_payments"));
            totals.setBalance(rs.getBigDecimal("balance"));
            return totals;
        }, tenantIdentifier, tenantIdentifier, tenantIdentifier, tenantIdentifier);
    }

    public Optional<PlatformTenantBillingAlert> findAlert(String tenantIdentifier) {
        String sql = """
                SELECT id, tenant_identifier, enabled, active, message, due_amount,
                       created_at, updated_at, resolved_at
                FROM %s.tenant_billing_alerts
                WHERE tenant_identifier = ?
                """.formatted(schema());
        return jdbcTemplate.query(sql, alertRowMapper(), tenantIdentifier).stream().findFirst();
    }

    public void createAlert(String tenantIdentifier, boolean enabled, boolean active, String message,
            BigDecimal dueAmount) {
        String sql = """
                INSERT INTO %s.tenant_billing_alerts
                    (tenant_identifier, enabled, active, message, due_amount)
                VALUES (?, ?, ?, ?, ?)
                """.formatted(schema());
        jdbcTemplate.update(sql, tenantIdentifier, enabled, active, message, dueAmount);
    }

    public void updateAlert(String tenantIdentifier, boolean enabled, boolean active, String message,
            BigDecimal dueAmount) {
        String sql = """
                UPDATE %s.tenant_billing_alerts
                SET enabled = ?, active = ?, message = ?, due_amount = ?,
                    resolved_at = CASE WHEN ? THEN NULL ELSE COALESCE(resolved_at, CURRENT_TIMESTAMP) END,
                    updated_at = CURRENT_TIMESTAMP
                WHERE tenant_identifier = ?
                """.formatted(schema());
        jdbcTemplate.update(sql, enabled, active, message, dueAmount, active, tenantIdentifier);
    }

    private String schema() {
        return platformProperties.getSchema();
    }

    private RowMapper<PlatformTenantCharge> chargeRowMapper() {
        return (rs, rowNum) -> {
            PlatformTenantCharge charge = new PlatformTenantCharge();
            charge.setId(rs.getLong("id"));
            charge.setTenantIdentifier(rs.getString("tenant_identifier"));
            charge.setDescription(rs.getString("description"));
            charge.setAmount(rs.getBigDecimal("amount"));
            charge.setChargeDate(rs.getObject("charge_date", LocalDate.class));
            charge.setCreatedAt(rs.getObject("created_at", java.time.OffsetDateTime.class));
            charge.setChargeTypeId(rs.getObject("charge_type_id", Long.class));
            charge.setReference(rs.getString("reference"));
            charge.setFromMonthBs(rs.getString("from_month_bs"));
            charge.setToMonthBs(rs.getString("to_month_bs"));
            charge.setMonthlyRate(rs.getBigDecimal("monthly_rate"));
            return charge;
        };
    }

    private RowMapper<PlatformTenantPayment> paymentRowMapper() {
        return (rs, rowNum) -> {
            PlatformTenantPayment payment = new PlatformTenantPayment();
            payment.setId(rs.getLong("id"));
            payment.setTenantIdentifier(rs.getString("tenant_identifier"));
            payment.setAmount(rs.getBigDecimal("amount"));
            payment.setPaymentDate(rs.getObject("payment_date", LocalDate.class));
            payment.setDescription(rs.getString("description"));
            payment.setReference(rs.getString("reference"));
            payment.setCreatedAt(rs.getObject("created_at", java.time.OffsetDateTime.class));
            return payment;
        };
    }

    private RowMapper<PlatformTenantBillingAlert> alertRowMapper() {
        return (rs, rowNum) -> {
            PlatformTenantBillingAlert alert = new PlatformTenantBillingAlert();
            alert.setId(rs.getLong("id"));
            alert.setTenantIdentifier(rs.getString("tenant_identifier"));
            alert.setEnabled(rs.getBoolean("enabled"));
            alert.setActive(rs.getBoolean("active"));
            alert.setMessage(rs.getString("message"));
            alert.setDueAmount(rs.getBigDecimal("due_amount"));
            alert.setCreatedAt(rs.getObject("created_at", java.time.OffsetDateTime.class));
            alert.setUpdatedAt(rs.getObject("updated_at", java.time.OffsetDateTime.class));
            alert.setResolvedAt(rs.getObject("resolved_at", java.time.OffsetDateTime.class));
            return alert;
        };
    }
}
