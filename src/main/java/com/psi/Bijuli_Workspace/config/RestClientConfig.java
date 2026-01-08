package com.psi.Bijuli_Workspace.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Objects;

@Configuration
public class RestClientConfig {

    private final NepalPayConfigurationProperties properties;

    public RestClientConfig(NepalPayConfigurationProperties properties) {
        this.properties = properties;
    }

    public RestClient restClientForTenant(String tenantId) {

        var tenant = properties.getTenantConfig(tenantId);

        return RestClient.builder()
                .baseUrl(Objects.requireNonNull(properties.getApi().getBaseUrl(), "Base URL cannot be null"))
                .defaultHeader("Authorization",
                        tenant.getClientAuth().getAuthorization())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
