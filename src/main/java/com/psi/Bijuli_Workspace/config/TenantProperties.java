package com.psi.Bijuli_Workspace.config;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.multi-tenant")
public class TenantProperties {

    private List<String> schemas = new ArrayList<>();
    private String publicSchema = "public";

    public List<String> getSchemas() {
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

    public boolean isValidTenant(String tenant) {
        return schemas.contains(tenant);
    }

    public boolean isValidSchema(String schema) {
        return getAllSchemas().contains(schema);
    }

    public List<String> getAllSchemas() {
        List<String> allSchemas = new ArrayList<>();
        if (publicSchema != null && !publicSchema.isBlank()) {
            allSchemas.add(publicSchema);
        }
        allSchemas.addAll(schemas);
        return allSchemas;
    }

    public String getUserLookupQuery() {
        if (schemas.isEmpty()) {
            return "SELECT username, password, title, photo, branch_id FROM " + publicSchema + ".users WHERE username = :username LIMIT 1";
        }

        return schemas.stream()
                .map(schema -> "SELECT username, password, title, photo, branch_id FROM " + schema + ".users WHERE username = :username")
                .collect(Collectors.joining(" UNION ALL ")) + " LIMIT 1";
    }
}
