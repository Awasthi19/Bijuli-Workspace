package com.psi.Bijuli_Workspace.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "nepalpay")
public class NepalPayConfigurationProperties {

    private Api api = new Api();
    private Map<String, TenantConfig> tenants = new HashMap<>();

    // Get configuration for specific tenant
    public TenantConfig getTenantConfig(String tenantId) {
        TenantConfig config = tenants.get(tenantId);
        if (config == null) {
            throw new IllegalArgumentException("No configuration found for tenant: " + tenantId);
        }
        return config;
    }

    // Getters and setters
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

    // Nested static classes
    public static class Api {
        private String reportEndpoint;
        private String generateQrEndpoint;
        private String baseUrl;

        public String getReportEndpoint() {
            return reportEndpoint;
        }

        public void setReportEndpoint(String reportEndpoint) {
            this.reportEndpoint = reportEndpoint;
        }

        public String getGenerateQrEndpoint() {
            return generateQrEndpoint;
        }

        public void setGenerateQrEndpoint(String generateQrEndpoint) {
            this.generateQrEndpoint = generateQrEndpoint;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class TenantConfig {
        private Merchant merchant = new Merchant();
        private QrToken qrToken = new QrToken();
        private WebSocket webSocket = new WebSocket();
        private ClientAuth clientAuth = new ClientAuth();

        public Merchant getMerchant() {
            return merchant;
        }

        public void setMerchant(Merchant merchant) {
            this.merchant = merchant;
        }

        public QrToken getQrToken() {
            return qrToken;
        }

        public void setQrToken(QrToken qrToken) {
            this.qrToken = qrToken;
        }

        // ADDED THESE GETTER/SETTER
        public WebSocket getWebSocket() {
            return webSocket;
        }

        public void setWebSocket(WebSocket webSocket) {
            this.webSocket = webSocket;
        }

        public ClientAuth getClientAuth() {
            return clientAuth;
        }

        public void setClientAuth(ClientAuth clientAuth) {
            this.clientAuth = clientAuth;
        }
    }

    public static class Merchant {
        private int pointOfInitialization;
        private String acquirerId;
        private String merchantId;
        private String merchantName;
        private int merchantCategoryCode;
        private String merchantCountry;
        private String merchantCity;
        private String merchantPostalCode;
        private String merchantLanguage;
        private int transactionCurrency;
        private String convenienceFeeFixed;
        private String billNumber;
        private String storeLabel;
        private String terminalLabel;
        private String purposeOfTransaction;

        public int getPointOfInitialization() {
            return pointOfInitialization;
        }

        public void setPointOfInitialization(int pointOfInitialization) {
            this.pointOfInitialization = pointOfInitialization;
        }

        public String getAcquirerId() {
            return acquirerId;
        }

        public void setAcquirerId(String acquirerId) {
            this.acquirerId = acquirerId;
        }

        public String getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public int getMerchantCategoryCode() {
            return merchantCategoryCode;
        }

        public void setMerchantCategoryCode(int merchantCategoryCode) {
            this.merchantCategoryCode = merchantCategoryCode;
        }

        public String getMerchantCountry() {
            return merchantCountry;
        }

        public void setMerchantCountry(String merchantCountry) {
            this.merchantCountry = merchantCountry;
        }

        public String getMerchantCity() {
            return merchantCity;
        }

        public void setMerchantCity(String merchantCity) {
            this.merchantCity = merchantCity;
        }

        public String getMerchantPostalCode() {
            return merchantPostalCode;
        }

        public void setMerchantPostalCode(String merchantPostalCode) {
            this.merchantPostalCode = merchantPostalCode;
        }

        public String getMerchantLanguage() {
            return merchantLanguage;
        }

        public void setMerchantLanguage(String merchantLanguage) {
            this.merchantLanguage = merchantLanguage;
        }

        public int getTransactionCurrency() {
            return transactionCurrency;
        }

        public void setTransactionCurrency(int transactionCurrency) {
            this.transactionCurrency = transactionCurrency;
        }

        public String getConvenienceFeeFixed() {
            return convenienceFeeFixed;
        }

        public void setConvenienceFeeFixed(String convenienceFeeFixed) {
            this.convenienceFeeFixed = convenienceFeeFixed;
        }

        public String getBillNumber() {
            return billNumber;
        }

        public void setBillNumber(String billNumber) {
            this.billNumber = billNumber;
        }

        public String getStoreLabel() {
            return storeLabel;
        }

        public void setStoreLabel(String storeLabel) {
            this.storeLabel = storeLabel;
        }

        public String getTerminalLabel() {
            return terminalLabel;
        }

        public void setTerminalLabel(String terminalLabel) {
            this.terminalLabel = terminalLabel;
        }

        public String getPurposeOfTransaction() {
            return purposeOfTransaction;
        }

        public void setPurposeOfTransaction(String purposeOfTransaction) {
            this.purposeOfTransaction = purposeOfTransaction;
        }
    }

    public static class QrToken {
        private int merchantCategoryCode;
        private int transactionCurrency;
        private String convenienceFee;
        private String userName;

        private String pfxPath;
        private String pfxPassword;
        private String pfxAlias;

        public int getMerchantCategoryCode() {
            return merchantCategoryCode;
        }

        public void setMerchantCategoryCode(int merchantCategoryCode) {
            this.merchantCategoryCode = merchantCategoryCode;
        }

        public int getTransactionCurrency() {
            return transactionCurrency;
        }

        public void setTransactionCurrency(int transactionCurrency) {
            this.transactionCurrency = transactionCurrency;
        }

        public String getConvenienceFee() {
            return convenienceFee;
        }

        public void setConvenienceFee(String convenienceFee) {
            this.convenienceFee = convenienceFee;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getPfxPath() {
            return pfxPath;
        }

        public void setPfxPath(String pfxPath) {
            this.pfxPath = pfxPath;
        }

        public String getPfxPassword() {
            return pfxPassword;
        }

        public void setPfxPassword(String pfxPassword) {
            this.pfxPassword = pfxPassword;
        }

        public String getPfxAlias() {
            return pfxAlias;
        }

        public void setPfxAlias(String pfxAlias) {
            this.pfxAlias = pfxAlias;
        }

    }

    public static class WebSocket {
        private String connectionTimeout;
        private String userName;
        private String encryptedApiToken;

        public String getConnectionTimeout() {
            return connectionTimeout;
        }

        public void setConnectionTimeout(String connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getEncryptedApiToken() {
            return encryptedApiToken;
        }

        public void setEncryptedApiToken(String encryptedApiToken) {
            this.encryptedApiToken = encryptedApiToken;
        }
    }

    public static class ClientAuth {
        private String authorization;

        public String getAuthorization() {
            return authorization;
        }

        public void setAuthorization(String authorization) {
            this.authorization = authorization;
        }
    }

}
