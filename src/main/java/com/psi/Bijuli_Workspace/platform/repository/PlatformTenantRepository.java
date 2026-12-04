package com.psi.Bijuli_Workspace.platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.config.PlatformProperties;
import com.psi.Bijuli_Workspace.platform.dto.OnlinePaymentTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenant;

@Repository
public class PlatformTenantRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PlatformProperties platformProperties;

    public PlatformTenantRepository(JdbcTemplate jdbcTemplate, PlatformProperties platformProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.platformProperties = platformProperties;
    }

    public List<PlatformTenant> findAll() {
        String sql = """
                SELECT id, identifier, name, utility_type, online_payment_enabled, active, created_at, updated_at
                FROM %s.tenants
                ORDER BY id
                """.formatted(platformProperties.getSchema());
        return jdbcTemplate.query(sql, tenantRowMapper());
    }

    public List<String> findActiveTenantIdentifiers() {
        String sql = """
                SELECT identifier
                FROM %s.tenants
                WHERE active = true
                ORDER BY id
                """.formatted(platformProperties.getSchema());
        return jdbcTemplate.queryForList(sql, String.class);
    }

    public List<OnlinePaymentTenantResponse> findOnlinePaymentEnabledTenants() {
        String sql = """
                SELECT identifier, name, utility_type
                FROM %s.tenants
                WHERE active = true AND online_payment_enabled = true
                ORDER BY id
                """.formatted(platformProperties.getSchema());
        return jdbcTemplate.query(sql, onlinePaymentRowMapper());
    }

    public List<OnlinePaymentTenantResponse> findOnlinePaymentEnabledTenantsByUtilityType(String utilityType) {
        String sql = """
                SELECT identifier, name, utility_type
                FROM %s.tenants
                WHERE active = true AND online_payment_enabled = true AND utility_type = ?
                ORDER BY id
                """.formatted(platformProperties.getSchema());
        return jdbcTemplate.query(sql, onlinePaymentRowMapper(), utilityType);
    }

    public Optional<PlatformTenant> findByIdentifier(String identifier) {
        String sql = """
                SELECT id, identifier, name, utility_type, online_payment_enabled, active, created_at, updated_at
                FROM %s.tenants
                WHERE identifier = ?
                LIMIT 1
                """.formatted(platformProperties.getSchema());
        List<PlatformTenant> tenants = jdbcTemplate.query(sql, tenantRowMapper(), identifier);
        return tenants.stream().findFirst();
    }

    public boolean schemaExists(String schemaName) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM information_schema.schemata
                    WHERE schema_name = ?
                )
                """;
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, schemaName);
        return Boolean.TRUE.equals(exists);
    }

    public void insert(PlatformTenantRequest request) {
        String sql = """
                INSERT INTO %s.tenants (identifier, name, utility_type, online_payment_enabled, active)
                VALUES (?, ?, ?, ?, ?)
                """.formatted(platformProperties.getSchema());
        jdbcTemplate.update(
                sql,
                request.getIdentifier(),
                request.getName(),
                request.getUtilityType(),
                request.getOnlinePaymentEnabled(),
                request.getActive());
    }

    public void update(String identifier, PlatformTenantRequest request) {
        String sql = """
                UPDATE %s.tenants
                SET name = ?, utility_type = ?, online_payment_enabled = ?, active = ?, updated_at = CURRENT_TIMESTAMP
                WHERE identifier = ?
                """.formatted(platformProperties.getSchema());
        jdbcTemplate.update(
                sql,
                request.getName(),
                request.getUtilityType(),
                request.getOnlinePaymentEnabled(),
                request.getActive(),
                identifier);
    }

    public void deleteByIdentifier(String identifier) {
        String sql = """
                DELETE FROM %s.tenants
                WHERE identifier = ?
                """.formatted(platformProperties.getSchema());
        jdbcTemplate.update(sql, identifier);
    }

    private RowMapper<PlatformTenant> tenantRowMapper() {
        return (rs, rowNum) -> {
            PlatformTenant tenant = new PlatformTenant();
            tenant.setId(rs.getLong("id"));
            tenant.setIdentifier(rs.getString("identifier"));
            tenant.setName(rs.getString("name"));
            tenant.setUtilityType(rs.getString("utility_type"));
            tenant.setOnlinePaymentEnabled(rs.getBoolean("online_payment_enabled"));
            tenant.setActive(rs.getBoolean("active"));
            tenant.setCreatedAt(rs.getObject("created_at", java.time.OffsetDateTime.class));
            tenant.setUpdatedAt(rs.getObject("updated_at", java.time.OffsetDateTime.class));
            return tenant;
        };
    }

    private RowMapper<OnlinePaymentTenantResponse> onlinePaymentRowMapper() {
        return (rs, rowNum) -> {
            OnlinePaymentTenantResponse response = new OnlinePaymentTenantResponse();
            response.setIdentifier(rs.getString("identifier"));
            response.setName(rs.getString("name"));
            response.setUtilityType(rs.getString("utility_type"));
            return response;
        };
    }
}
