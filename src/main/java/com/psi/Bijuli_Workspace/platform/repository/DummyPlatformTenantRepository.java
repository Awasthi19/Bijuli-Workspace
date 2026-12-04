package com.psi.Bijuli_Workspace.platform.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.config.PlatformProperties;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.OnlinePaymentTenantResponse;

@Repository
public class DummyPlatformTenantRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PlatformProperties platformProperties;
    private final ObjectMapper objectMapper;

    public DummyPlatformTenantRepository(JdbcTemplate jdbcTemplate, PlatformProperties platformProperties,
            ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.platformProperties = platformProperties;
        this.objectMapper = objectMapper;
    }

    public List<DummyPlatformTenantResponse> findAll() {
        String sql = """
                SELECT id, data ->> 'identifier' AS identifier, data ->> 'name' AS name, data ->> 'utilityType' AS utility_type,
                       COALESCE((data ->> 'onlinePaymentEnabled')::boolean, false) AS online_payment_enabled
                FROM %s.dummy_tenants
                ORDER BY id
                """.formatted(schema());
        return jdbcTemplate.query(sql, dummyRowMapper());
    }

    public List<OnlinePaymentTenantResponse> findOnlinePaymentEnabled(String utilityType) {
        String sql = """
                SELECT id, data ->> 'identifier' AS identifier, data ->> 'name' AS name, data ->> 'utilityType' AS utility_type,
                       COALESCE((data ->> 'onlinePaymentEnabled')::boolean, false) AS online_payment_enabled
                FROM %s.dummy_tenants
                WHERE COALESCE((data ->> 'onlinePaymentEnabled')::boolean, false) = true
                  AND data ->> 'utilityType' = ?
                ORDER BY id
                """.formatted(schema());
        return jdbcTemplate.query(sql, onlinePaymentRowMapper(), utilityType);
    }

    public Long insert(DummyPlatformTenantRequest request) {
        Long id = jdbcTemplate.queryForObject(
                "SELECT nextval('" + schema() + ".dummy_tenants_id_seq')", Long.class);
        String sql = """
                INSERT INTO %s.dummy_tenants (id, data)
                VALUES (?, ?::jsonb)
                """.formatted(schema());
        jdbcTemplate.update(sql, id, json(request, identifier(id)));
        return id;
    }

    public List<Long> insertAll(List<DummyPlatformTenantRequest> requests) {
        List<Long> ids = jdbcTemplate.query(
                "SELECT nextval('" + schema() + ".dummy_tenants_id_seq') FROM generate_series(1, ?)",
                (rs, rowNum) -> rs.getLong(1), requests.size());
        List<InsertRow> rows = new java.util.ArrayList<>(requests.size());
        for (int i = 0; i < requests.size(); i++) {
            rows.add(new InsertRow(ids.get(i), requests.get(i)));
        }
        String sql = "INSERT INTO " + schema() + ".dummy_tenants (id, data) VALUES (?, ?::jsonb)";
        jdbcTemplate.batchUpdate(sql, rows, rows.size(), (statement, row) -> {
            statement.setLong(1, row.id());
            statement.setString(2, json(row.request(), identifier(row.id())));
        });
        return ids;
    }

    public void update(Long id, DummyPlatformTenantRequest request) {
        String sql = """
                UPDATE %s.dummy_tenants
                SET data = ?::jsonb, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """.formatted(schema());
        jdbcTemplate.update(sql, json(request, identifier(id)), id);
    }

    public void updateAll(List<Long> ids, List<DummyPlatformTenantRequest> requests) {
        List<UpdateRow> rows = new java.util.ArrayList<>(ids.size());
        for (int i = 0; i < ids.size(); i++) {
            rows.add(new UpdateRow(ids.get(i), requests.get(i)));
        }
        String sql = "UPDATE " + schema()
                + ".dummy_tenants SET data = ?::jsonb, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        jdbcTemplate.batchUpdate(sql, rows, rows.size(), (statement, row) -> {
            statement.setString(1, json(row.request(), identifier(row.id())));
            statement.setLong(2, row.id());
        });
    }

    public boolean exists(Long id) {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM " + schema() + ".dummy_tenants WHERE id = ?)",
                Boolean.class, id);
        return Boolean.TRUE.equals(exists);
    }

    public void delete(Long id) {
        jdbcTemplate.update("DELETE FROM " + schema() + ".dummy_tenants WHERE id = ?", id);
    }

    public void deleteAll(List<Long> ids) {
        String sql = "DELETE FROM " + schema() + ".dummy_tenants WHERE id = ?";
        jdbcTemplate.batchUpdate(sql, ids, ids.size(), (statement, id) -> statement.setLong(1, id));
    }

    public void deleteAllAndResetIds() {
        jdbcTemplate.execute("TRUNCATE TABLE " + schema() + ".dummy_tenants RESTART IDENTITY");
        jdbcTemplate.execute("ALTER SEQUENCE " + schema() + ".dummy_tenants_id_seq RESTART WITH 1");
    }

    private String json(DummyPlatformTenantRequest request, String identifier) {
        try {
            return objectMapper.writeValueAsString(java.util.Map.of(
                    "identifier", identifier,
                    "name", request.getName().trim(),
                    "utilityType", request.getUtilityType(),
                    "onlinePaymentEnabled", request.getOnlinePaymentEnabled()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize dummy tenant data", exception);
        }
    }

    private RowMapper<DummyPlatformTenantResponse> dummyRowMapper() {
        return (rs, rowNum) -> {
            DummyPlatformTenantResponse response = new DummyPlatformTenantResponse();
            response.setId(rs.getLong("id"));
            response.setIdentifier(rs.getString("identifier") != null
                    ? rs.getString("identifier") : identifier(response.getId()));
            response.setName(rs.getString("name"));
            response.setUtilityType(rs.getString("utility_type"));
            response.setOnlinePaymentEnabled(rs.getBoolean("online_payment_enabled"));
            return response;
        };
    }

    private RowMapper<OnlinePaymentTenantResponse> onlinePaymentRowMapper() {
        return (rs, rowNum) -> {
            OnlinePaymentTenantResponse response = new OnlinePaymentTenantResponse();
            String storedIdentifier = rs.getString("identifier");
            response.setIdentifier(storedIdentifier != null
                    ? storedIdentifier : identifier(rs.getLong("id")));
            response.setName(rs.getString("name"));
            response.setUtilityType(rs.getString("utility_type"));
            response.setDummy(true);
            return response;
        };
    }

    private String identifier(Long id) {
        return "dummy" + id;
    }

    private String schema() {
        return platformProperties.getSchema();
    }

    private record InsertRow(Long id, DummyPlatformTenantRequest request) {}

    private record UpdateRow(Long id, DummyPlatformTenantRequest request) {}
}
