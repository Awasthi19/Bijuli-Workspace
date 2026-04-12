package com.psi.Bijuli_Workspace.config;

import java.util.Objects;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class FonepayRestClientConfig {

    private final FonepayConfigurationProperties properties;

    public FonepayRestClientConfig(FonepayConfigurationProperties properties) {
        this.properties = properties;
    }

    /** Points at clientapi.fonepay.com */
    public RestClient restClientForTenant(String tenantId) {
        return RestClient.builder()
                .baseUrl(Objects.requireNonNull(properties.getApi().getBaseUrl()))
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** Points at merchantapi.fonepay.com (dynamic QR) */
    public RestClient qrRestClientForTenant(String tenantId) {
        return RestClient.builder()
                .baseUrl(Objects.requireNonNull(properties.getApi().getDynamicQrBaseUrl()))
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
