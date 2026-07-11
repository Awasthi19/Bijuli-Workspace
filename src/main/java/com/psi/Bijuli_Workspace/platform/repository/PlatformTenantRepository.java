package com.psi.Bijuli_Workspace.platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.config.PlatformProperties;
import com.psi.Bijuli_Workspace.platform.dto.OnlinePaymentTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantResponse;

@Repository
public class PlatformTenantRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PlatformProperties platformProperties;

    public PlatformTenantRepository(JdbcTemplate jdbcTemplate, PlatformProperties platformProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.platformProperties = platformProperties;
    }

    public List<PlatformTenantResponse> findAll() {
        String sql = """
                SELECT id, identifier, name, online_payment_enabled, active, created_at, updated_at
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
                SELECT identifier, name
                FROM %s.tenants
                WHERE active = true AND online_payment_enabled = true
                ORDER BY id
                """.formatted(platformProperties.getSchema());
        return jdbcTemplate.query(sql, onlinePaymentRowMapper());
    }

    public Optional<PlatformTenantResponse> findByIdentifier(String identifier) {
        String sql = """
                SELECT id, identifier, name, online_payment_enabled, active, created_at, updated_at
                FROM %s.tenants
                WHERE identifier = ?
                LIMIT 1
                """.formatted(platformProperties.getSchema());
        List<PlatformTenantResponse> tenants = jdbcTemplate.query(sql, tenantRowMapper(), identifier);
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
                INSERT INTO %s.tenants (identifier, name, online_payment_enabled, active)
                VALUES (?, ?, ?, ?)
                """.formatted(platformProperties.getSchema());
        jdbcTemplate.update(
                sql,
                request.getIdentifier(),
                request.getName(),
                request.getOnlinePaymentEnabled(),
                request.getActive());
    }

    public void update(String identifier, PlatformTenantRequest request) {
        String sql = """
                UPDATE %s.tenants
                SET name = ?, online_payment_enabled = ?, active = ?, updated_at = CURRENT_TIMESTAMP
                WHERE identifier = ?
                """.formatted(platformProperties.getSchema());
        jdbcTemplate.update(
                sql,
                request.getName(),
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

    private RowMapper<PlatformTenantResponse> tenantRowMapper() {
        return (rs, rowNum) -> {
            PlatformTenantResponse response = new PlatformTenantResponse();
            response.setId(rs.getLong("id"));
            response.setIdentifier(rs.getString("identifier"));
            response.setName(rs.getString("name"));
            response.setOnlinePaymentEnabled(rs.getBoolean("online_payment_enabled"));
            response.setActive(rs.getBoolean("active"));
            response.setCreatedAt(rs.getObject("created_at", java.time.OffsetDateTime.class));
            response.setUpdatedAt(rs.getObject("updated_at", java.time.OffsetDateTime.class));
            return response;
        };
    }

    private RowMapper<OnlinePaymentTenantResponse> onlinePaymentRowMapper() {
        return (rs, rowNum) -> {
            OnlinePaymentTenantResponse response = new OnlinePaymentTenantResponse();
            response.setIdentifier(rs.getString("identifier"));
            response.setName(rs.getString("name"));
            return response;
        };
    }
}
