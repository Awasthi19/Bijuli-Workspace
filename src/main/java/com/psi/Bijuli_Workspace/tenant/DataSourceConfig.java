package com.psi.Bijuli_Workspace.tenant;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() {
        MultiTenantDataSource multiTenantDataSource = new MultiTenantDataSource();

        // Hardcoded tenants for simplicity (tenant1, tenant2, tenant3, test)
        Map<Object, Object> dataSourceMap = new HashMap<>();
        dataSourceMap.put("tenant1", createDataSource("tenant1"));
        dataSourceMap.put("tenant2", createDataSource("tenant2"));
        dataSourceMap.put("tenant3", createDataSource("tenant3"));
        dataSourceMap.put("test", createDataSource("test"));

        multiTenantDataSource.setTargetDataSources(dataSourceMap);
        multiTenantDataSource.setDefaultTargetDataSource(createDataSource("public")); // Default schema
        multiTenantDataSource.afterPropertiesSet(); // Initialize the DataSource
        return multiTenantDataSource;
    }

    private DataSource createDataSource(String schema) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5432/bijuliDB?currentSchema=" + schema);
        dataSource.setUsername("psi"); // Replace with your DB username
        dataSource.setPassword("1234"); // Replace with your DB password
        return dataSource;
    }
}