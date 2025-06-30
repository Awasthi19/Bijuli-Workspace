package com.psi.Bijuli_Workspace.config;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Configuration
public class KeyConfig {

    @Value("${pfx.path}")
    private String pfxPath;

    @Value("${pfx.password}")
    private String pfxPassword;

    @Value("${pfx.alias}")  
    private String keyAlias;

    @Bean
    public PrivateKey privateKey() throws Exception {
        KeyStore keystore = KeyStore.getInstance("PKCS12");
        
        // Load from classpath instead of file system
        Resource resource = new ClassPathResource(pfxPath.replace("classpath:", ""));
        try (InputStream inputStream = resource.getInputStream()) {
            keystore.load(inputStream, pfxPassword.toCharArray());
        }

        return (PrivateKey) keystore.getKey(keyAlias, pfxPassword.toCharArray());
    }
}