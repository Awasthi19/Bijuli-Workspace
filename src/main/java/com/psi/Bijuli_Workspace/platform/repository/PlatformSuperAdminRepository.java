package com.psi.Bijuli_Workspace.platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.config.PlatformProperties;
import com.psi.Bijuli_Workspace.platform.model.PlatformSuperAdmin;

@Repository
public class PlatformSuperAdminRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PlatformProperties platformProperties;

    public PlatformSuperAdminRepository(JdbcTemplate jdbcTemplate, PlatformProperties platformProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.platformProperties = platformProperties;
    }

    public Optional<PlatformSuperAdmin> findActiveByUsername(String username) {
        String sql = """
                SELECT id, username, password, display_name, active, created_at, updated_at
                FROM %s.super_admins
                WHERE username = ? AND active = true
                LIMIT 1
                """.formatted(platformProperties.getSchema());

        List<PlatformSuperAdmin> admins = jdbcTemplate.query(sql, rowMapper(), username);
        return admins.stream().findFirst();
    }

    private RowMapper<PlatformSuperAdmin> rowMapper() {
        return (rs, rowNum) -> {
            PlatformSuperAdmin admin = new PlatformSuperAdmin();
            admin.setId(rs.getLong("id"));
            admin.setUsername(rs.getString("username"));
            admin.setPassword(rs.getString("password"));
            admin.setDisplayName(rs.getString("display_name"));
            admin.setActive(rs.getBoolean("active"));
            admin.setCreatedAt(rs.getObject("created_at", java.time.OffsetDateTime.class));
            admin.setUpdatedAt(rs.getObject("updated_at", java.time.OffsetDateTime.class));
            return admin;
        };
    }
}
