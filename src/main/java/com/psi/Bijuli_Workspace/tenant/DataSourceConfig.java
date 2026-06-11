package com.psi.Bijuli_Workspace.tenant;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() {
        MultiTenantDataSource multiTenantDataSource = new MultiTenantDataSource();

        // Hardcoded tenants for simplicity (tenant1, tenant2, tenant3, tenant4, test)
        Map<Object, Object> dataSourceMap = new ConcurrentHashMap<>();
        dataSourceMap.put("tenant1", createDataSource("tenant1"));
        dataSourceMap.put("tenant2", createDataSource("tenant2"));
        dataSourceMap.put("tenant3", createDataSource("tenant3"));
        dataSourceMap.put("tenant4", createDataSource("tenant4"));
        dataSourceMap.put("test", createDataSource("test"));

        multiTenantDataSource.setTargetDataSources(dataSourceMap);
        multiTenantDataSource.setDefaultTargetDataSource(createDataSource("public")); // Default schema
        multiTenantDataSource.afterPropertiesSet(); // Initialize the DataSource
        return multiTenantDataSource;
    }

    private DataSource createDataSource(String schema) {

        if (!List.of("public", "tenant1", "tenant2", "tenant3", "tenant4", "test").contains(schema)) {
            throw new RuntimeException("Invalid schema: " + schema);
        }

        HikariDataSource dataSource = new HikariDataSource() {

            @Override
            public Connection getConnection() throws SQLException {
                Connection connection = super.getConnection();

                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("SET search_path TO " + schema + ", public");
                }

                return connection;
            }
        };

        dataSource.setJdbcUrl("jdbc:postgresql://localhost:5432/bijuliDB");
        dataSource.setUsername("psi");
        dataSource.setPassword("1234");

        dataSource.setMaximumPoolSize(5);
        dataSource.setMinimumIdle(1);

        return dataSource;
    }

}