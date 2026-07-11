package com.psi.Bijuli_Workspace.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.multi-tenant")
public class TenantProperties {

    private List<String> schemas = new ArrayList<>();
    private String publicSchema = "public";
    private volatile List<String> cachedSchemas = new ArrayList<>();
    private volatile boolean cacheLoaded;

    public List<String> getSchemas() {
        if (cacheLoaded) {
            return new ArrayList<>(cachedSchemas);
        }
        return schemas;
    }

    public void setSchemas(List<String> schemas) {
        this.schemas = schemas == null ? new ArrayList<>() : schemas;
    }

    public String getPublicSchema() {
        return publicSchema;
    }

    public void setPublicSchema(String publicSchema) {
        this.publicSchema = publicSchema;
    }

    public void updateCachedSchemas(Collection<String> schemas) {
        this.cachedSchemas = schemas == null ? new ArrayList<>() : new ArrayList<>(schemas);
        this.cacheLoaded = true;
    }

    public boolean isValidTenant(String tenant) {
        return getSchemas().contains(tenant);
    }

    public boolean isValidSchema(String schema) {
        return getAllSchemas().contains(schema);
    }

    public List<String> getAllSchemas() {
        List<String> allSchemas = new ArrayList<>();
        if (publicSchema != null && !publicSchema.isBlank()) {
            allSchemas.add(publicSchema);
        }
        allSchemas.addAll(getSchemas());
        return allSchemas;
    }

    public String getUserLookupQuery() {
        if (getSchemas().isEmpty()) {
            return "SELECT username, password, title, photo, branch_id FROM " + publicSchema + ".users WHERE username = :username LIMIT 1";
        }

        return getSchemas().stream()
                .map(schema -> "SELECT username, password, title, photo, branch_id FROM " + schema + ".users WHERE username = :username")
                .collect(Collectors.joining(" UNION ALL ")) + " LIMIT 1";
    }
}
