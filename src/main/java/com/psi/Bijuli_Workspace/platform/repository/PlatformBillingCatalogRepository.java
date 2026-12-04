package com.psi.Bijuli_Workspace.platform.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.psi.Bijuli_Workspace.config.PlatformProperties;

@Repository
public class PlatformBillingCatalogRepository {
    public record ChargeType(Long id, String name, boolean hosting) {}
    public record HostingPlan(String startMonthBs, BigDecimal monthlyRate) {}
    private final JdbcTemplate jdbc;
    private final String schema;

    public PlatformBillingCatalogRepository(JdbcTemplate jdbc, PlatformProperties properties) {
        this.jdbc = jdbc;
        this.schema = properties.getSchema();
    }

    public List<ChargeType> types() {
        return jdbc.query("SELECT id, name, hosting FROM " + schema + ".charge_types ORDER BY id",
                (rs, n) -> new ChargeType(rs.getLong("id"), rs.getString("name"), rs.getBoolean("hosting")));
    }

    public ChargeType addType(String name) {
        jdbc.update("INSERT INTO " + schema + ".charge_types (name) VALUES (?) ON CONFLICT DO NOTHING", name);
        return types().stream().filter(t -> t.name().equalsIgnoreCase(name)).findFirst().orElseThrow();
    }

    public Optional<HostingPlan> plan(String tenant) {
        return jdbc.query("SELECT start_month_bs, monthly_rate FROM " + schema
                + ".tenant_hosting_plans WHERE tenant_identifier = ?",
                (rs, n) -> new HostingPlan(rs.getString("start_month_bs"), rs.getBigDecimal("monthly_rate")),
                tenant).stream().findFirst();
    }

    public void savePlan(String tenant, HostingPlan plan) {
        jdbc.update("INSERT INTO " + schema + ".tenant_hosting_plans (tenant_identifier, start_month_bs, monthly_rate)"
                + " VALUES (?, ?, ?) ON CONFLICT (tenant_identifier) DO UPDATE"
                + " SET start_month_bs = EXCLUDED.start_month_bs, monthly_rate = EXCLUDED.monthly_rate",
                tenant, plan.startMonthBs(), plan.monthlyRate());
    }
}
