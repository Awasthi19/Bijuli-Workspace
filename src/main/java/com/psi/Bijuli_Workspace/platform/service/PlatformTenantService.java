package com.psi.Bijuli_Workspace.platform.service;

import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.platform.dto.OnlinePaymentTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantResponse;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenant;
import com.psi.Bijuli_Workspace.platform.repository.PlatformTenantRepository;

@Service
public class PlatformTenantService {

    private final PlatformTenantRepository platformTenantRepository;
    private final TenantProperties tenantProperties;

    public PlatformTenantService(PlatformTenantRepository platformTenantRepository, TenantProperties tenantProperties) {
        this.platformTenantRepository = platformTenantRepository;
        this.tenantProperties = tenantProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmTenantRegistry() {
        refreshTenantRegistry();
    }

    @Cacheable("platformTenants")
    public List<PlatformTenantResponse> getAllTenants() {
        return platformTenantRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Cacheable("platformOnlinePaymentTenants")
    public List<OnlinePaymentTenantResponse> getOnlinePaymentEnabledTenants() {
        return platformTenantRepository.findOnlinePaymentEnabledTenants();
    }

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants" }, allEntries = true)
    public PlatformTenantResponse createTenant(PlatformTenantRequest request) {
        PlatformTenantRequest normalized = normalizeAndValidate(request);
        validateSchemaExists(normalized.getIdentifier());
        platformTenantRepository.insert(normalized);
        return refreshAndFetch(normalized.getIdentifier());
    }

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants" }, allEntries = true)
    public PlatformTenantResponse updateTenant(String identifier, PlatformTenantRequest request) {
        PlatformTenantRequest normalized = normalizeAndValidate(request);
        if (Boolean.TRUE.equals(normalized.getActive())) {
            validateSchemaExists(identifier.trim());
        }
        platformTenantRepository.update(identifier, normalized);
        return refreshAndFetch(identifier);
    }

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants" }, allEntries = true)
    public void deleteTenant(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Tenant identifier is required");
        }
        String normalizedIdentifier = identifier.trim();
        if (platformTenantRepository.schemaExists(normalizedIdentifier)) {
            throw new IllegalArgumentException(
                    "Tenant schema '" + normalizedIdentifier + "' still exists. Drop the schema before deleting the tenant from the registry.");
        }
        platformTenantRepository.deleteByIdentifier(normalizedIdentifier);
        refreshTenantRegistry();
    }

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants" }, allEntries = true)
    public List<String> refreshTenantRegistry() {
        List<String> tenantIdentifiers = platformTenantRepository.findActiveTenantIdentifiers();
        tenantProperties.updateCachedSchemas(tenantIdentifiers);
        return tenantIdentifiers;
    }

    private PlatformTenantResponse refreshAndFetch(String identifier) {
        refreshTenantRegistry();
        return platformTenantRepository.findByIdentifier(identifier)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalStateException("Tenant not found after save: " + identifier));
    }

    private PlatformTenantResponse toResponse(PlatformTenant tenant) {
        PlatformTenantResponse response = new PlatformTenantResponse();
        response.setId(tenant.getId());
        response.setIdentifier(tenant.getIdentifier());
        response.setName(tenant.getName());
        response.setOnlinePaymentEnabled(tenant.isOnlinePaymentEnabled());
        response.setActive(tenant.isActive());
        response.setCreatedAt(tenant.getCreatedAt());
        response.setUpdatedAt(tenant.getUpdatedAt());
        return response;
    }

    private PlatformTenantRequest normalizeAndValidate(PlatformTenantRequest request) {
        validateTenantRequest(request);
        return normalize(request);
    }

    private void validateTenantRequest(PlatformTenantRequest request) {
        if (request.getIdentifier() == null || request.getIdentifier().isBlank()) {
            throw new IllegalArgumentException("Tenant identifier is required");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Tenant name is required");
        }
        if (request.getOnlinePaymentEnabled() == null) {
            throw new IllegalArgumentException("onlinePaymentEnabled is required");
        }
    }

    private void validateSchemaExists(String identifier) {
        if (!platformTenantRepository.schemaExists(identifier)) {
            throw new IllegalArgumentException(
                    "Tenant schema '" + identifier + "' does not exist. Create the schema before registering the tenant.");
        }
    }

    private PlatformTenantRequest normalize(PlatformTenantRequest request) {
        PlatformTenantRequest normalized = new PlatformTenantRequest();
        normalized.setIdentifier(request.getIdentifier().trim());
        normalized.setName(request.getName().trim());
        normalized.setOnlinePaymentEnabled(Boolean.TRUE.equals(request.getOnlinePaymentEnabled()));
        normalized.setActive(request.getActive() == null || Boolean.TRUE.equals(request.getActive()));
        return normalized;
    }
}
