package com.psi.Bijuli_Workspace.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;

@Configuration
public class KeyConfig {

    @Value("${pfx.path}")
    private String pfxPath;

    @Value("${pfx.password}")
    private String pfxPassword;

    @Value("${pfx.alias}")  // alias of the key inside the keystore
    private String keyAlias;

    @Bean
    public PrivateKey privateKey() throws Exception {
        KeyStore keystore = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(pfxPath)) {
            keystore.load(fis, pfxPassword.toCharArray());
        }

        return (PrivateKey) keystore.getKey(keyAlias, pfxPassword.toCharArray());
    }
}
