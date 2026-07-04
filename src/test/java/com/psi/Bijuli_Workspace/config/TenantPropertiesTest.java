package com.psi.Bijuli_Workspace.config;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class TenantPropertiesTest {

    @Test
    void shouldExposeConfiguredSchemasAndBuildLookupQuery() {
        TenantProperties properties = new TenantProperties();
        properties.setSchemas(Arrays.asList("tenant1", "tenant2", "test"));

        List<String> schemas = properties.getSchemas();

        assertEquals(3, schemas.size());
        assertTrue(schemas.contains("tenant1"));
        assertTrue(schemas.contains("tenant2"));
        assertTrue(schemas.contains("test"));
        assertTrue(properties.isValidTenant("tenant2"));
        assertTrue(properties.getUserLookupQuery().contains("tenant1.users"));
        assertTrue(properties.getUserLookupQuery().contains("tenant2.users"));
        assertTrue(properties.getUserLookupQuery().contains("test.users"));
    }
}
