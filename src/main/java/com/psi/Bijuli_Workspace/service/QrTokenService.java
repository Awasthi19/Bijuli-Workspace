package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties.TenantConfig;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Objects;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

@Service
public class QrTokenService {

    private final NepalPayConfigurationProperties properties;

    public QrTokenService(NepalPayConfigurationProperties properties) {
        this.properties = properties;
    }

    public String generateQrToken(
            String tenantId,
            String acquirerId,
            String merchantId,
            int merchantCategoryCode,
            int transactionCurrency,
            String transactionAmount,
            String billNumber,
            String userId) throws Exception {

        TenantConfig tenant = properties.getTenantConfig(tenantId);

        PrivateKey privateKey = loadPrivateKey(tenant);

        String tokenString = String.format(
                "%s,%s,%d,%d,%s,%s,%s",
                acquirerId,
                merchantId,
                merchantCategoryCode,
                transactionCurrency,
                transactionAmount,
                billNumber,
                userId);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(tokenString.getBytes(StandardCharsets.UTF_8));

        byte[] signedBytes = signature.sign();
        return Base64.getEncoder().encodeToString(signedBytes);
    }

    private PrivateKey loadPrivateKey(TenantConfig tenant) throws Exception {

        var qrToken = tenant.getQrToken();

        String pfxPath = Objects.requireNonNull(qrToken.getPfxPath(), "PFX path cannot be null");
        String sanitizedPath = Objects.requireNonNull(pfxPath.replace("classpath:", ""), "Sanitized path cannot be null");
        Resource resource = new ClassPathResource(sanitizedPath);

        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (InputStream inputStream = resource.getInputStream()) {
            keyStore.load(inputStream, qrToken.getPfxPassword().toCharArray());
        }

        return (PrivateKey) keyStore.getKey(
                qrToken.getPfxAlias(),
                qrToken.getPfxPassword().toCharArray());
    }
}
