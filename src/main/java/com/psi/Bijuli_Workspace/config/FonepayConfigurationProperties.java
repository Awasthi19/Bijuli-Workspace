package com.psi.Bijuli_Workspace.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "fonepay")
public class FonepayConfigurationProperties {

    private Api api = new Api();
    private Map<String, TenantConfig> tenants = new HashMap<>();

    public TenantConfig getTenantConfig(String tenantId) {
        TenantConfig config = tenants.get(tenantId);
        if (config == null)
            throw new IllegalArgumentException("No Fonepay configuration found for tenant: " + tenantId);
        return config;
    }

    // Getters/Setters ...
    public Api getApi() {
        return api;
    }

    public void setApi(Api api) {
        this.api = api;
    }

    public Map<String, TenantConfig> getTenants() {
        return tenants;
    }

    public void setTenants(Map<String, TenantConfig> tenants) {
        this.tenants = tenants;
    }

    public static class Api {
        private String baseUrl; // https://clientapi.fonepay.com
        private String dynamicQrBaseUrl; // https://merchantapi.fonepay.com/...
        private String webPaymentEndpoint; // /api/merchantRequest
        private String dynamicQrDownloadEndpoint; // /thirdPartyDynamicQrDownload
        private String dynamicQrStatusEndpoint; // /thirdPartyDynamicQrGetStatus
        // Getters/Setters ...

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getDynamicQrBaseUrl() {
            return dynamicQrBaseUrl;
        }

        public void setDynamicQrBaseUrl(String dynamicQrBaseUrl) {
            this.dynamicQrBaseUrl = dynamicQrBaseUrl;
        }

        public String getWebPaymentEndpoint() {
            return webPaymentEndpoint;
        }

        public void setWebPaymentEndpoint(String webPaymentEndpoint) {
            this.webPaymentEndpoint = webPaymentEndpoint;
        }

        public String getDynamicQrDownloadEndpoint() {
            return dynamicQrDownloadEndpoint;
        }

        public void setDynamicQrDownloadEndpoint(String dynamicQrDownloadEndpoint) {
            this.dynamicQrDownloadEndpoint = dynamicQrDownloadEndpoint;
        }

        public String getDynamicQrStatusEndpoint() {
            return dynamicQrStatusEndpoint;
        }

        public void setDynamicQrStatusEndpoint(String dynamicQrStatusEndpoint) {
            this.dynamicQrStatusEndpoint = dynamicQrStatusEndpoint;
        }

    }

    public static class TenantConfig {
        private Merchant merchant = new Merchant();
        private Auth auth = new Auth();
        // Getters/Setters ...

        public Merchant getMerchant() {
            return merchant;
        }

        public void setMerchant(Merchant merchant) {
            this.merchant = merchant;
        }

        public Auth getAuth() {
            return auth;
        }

        public void setAuth(Auth auth) {
            this.auth = auth;
        }

    }

    public static class Merchant {
        private String merchantCode;
        private String merchantSecret;
        private String currency; // "NPR"
        private String returnUrl;
        // Getters/Setters ...

        public String getMerchantCode() {
            return merchantCode;
        }

        public void setMerchantCode(String merchantCode) {
            this.merchantCode = merchantCode;
        }

        public String getMerchantSecret() {
            return merchantSecret;
        }

        public void setMerchantSecret(String merchantSecret) {
            this.merchantSecret = merchantSecret;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public String getReturnUrl() {
            return returnUrl;
        }

        public void setReturnUrl(String returnUrl) {
            this.returnUrl = returnUrl;
        }

    }

    public static class Auth {
        private String username;
        private String password;
        // Getters/Setters ...

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

    }
}
