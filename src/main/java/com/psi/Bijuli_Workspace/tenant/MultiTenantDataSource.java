package com.psi.Bijuli_Workspace.tenant;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class MultiTenantDataSource extends AbstractRoutingDataSource {
    @Override
    protected Object determineCurrentLookupKey() {
        String tenant = TenantContext.getTenant();

        if (tenant == null) {
            return "public";
        }

        return tenant;
    }
}