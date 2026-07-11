package com.psi.Bijuli_Workspace.tenant;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfig {

    @Autowired
    private TenantProperties tenantProperties;

    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource() {

            @Override
            public Connection getConnection() throws SQLException {
                Connection connection = super.getConnection();
                String schema = resolveSchema();

                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("SET search_path TO " + schema + ", public");
                }

                return connection;
            }
        };

        dataSource.setJdbcUrl(jdbcUrl);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        dataSource.setMaximumPoolSize(5);
        dataSource.setMinimumIdle(1);

        return dataSource;
    }

    private String resolveSchema() {
        String tenant = TenantContext.getTenant();

        if (tenant == null || tenant.isBlank()) {
            return tenantProperties.getPublicSchema();
        }

        if (!tenantProperties.isValidSchema(tenant)) {
            throw new IllegalArgumentException("Invalid schema: " + tenant);
        }

        return tenant;
    }
}
