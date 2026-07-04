package com.psi.Bijuli_Workspace.tenant;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfig {

    @Autowired
    private TenantProperties tenantProperties;

    @Bean
    public DataSource dataSource() {
        MultiTenantDataSource multiTenantDataSource = new MultiTenantDataSource();

        Map<Object, Object> dataSourceMap = new ConcurrentHashMap<>();
        tenantProperties.getSchemas().forEach(schema -> dataSourceMap.put(schema, createDataSource(schema)));

        multiTenantDataSource.setTargetDataSources(dataSourceMap);
        multiTenantDataSource.setDefaultTargetDataSource(createDataSource(tenantProperties.getPublicSchema())); // Default schema
        multiTenantDataSource.afterPropertiesSet(); // Initialize the DataSource
        return multiTenantDataSource;
    }

    private DataSource createDataSource(String schema) {

        if (!tenantProperties.isValidSchema(schema)) {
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