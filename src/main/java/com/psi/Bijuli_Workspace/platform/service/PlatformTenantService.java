package com.psi.Bijuli_Workspace.platform.service;

import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.DummyPlatformTenantUpdateRequest;
import com.psi.Bijuli_Workspace.platform.dto.OnlinePaymentTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantResponse;
import com.psi.Bijuli_Workspace.platform.dto.UtilityOnlinePaymentTenantResponse;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenant;
import com.psi.Bijuli_Workspace.platform.repository.PlatformTenantRepository;
import com.psi.Bijuli_Workspace.platform.repository.DummyPlatformTenantRepository;

@Service
public class PlatformTenantService {

    public static final String BIDDHUT = "BIDDHUT";
    public static final String KHANEPANI = "KHANEPANI";
    private static final String DEFAULT_UTILITY_TYPE = BIDDHUT;

    private final PlatformTenantRepository platformTenantRepository;
    private final DummyPlatformTenantRepository dummyPlatformTenantRepository;
    private final TenantProperties tenantProperties;

    public PlatformTenantService(PlatformTenantRepository platformTenantRepository,
            DummyPlatformTenantRepository dummyPlatformTenantRepository, TenantProperties tenantProperties) {
        this.platformTenantRepository = platformTenantRepository;
        this.dummyPlatformTenantRepository = dummyPlatformTenantRepository;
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

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public PlatformTenantResponse createTenant(PlatformTenantRequest request) {
        PlatformTenantRequest normalized = normalizeAndValidate(request);
        validateSchemaExists(normalized.getIdentifier());
        platformTenantRepository.insert(normalized);
        return refreshAndFetch(normalized.getIdentifier());
    }

    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public DummyPlatformTenantResponse createDummyTenant(DummyPlatformTenantRequest request) {
        DummyPlatformTenantRequest normalized = normalizeDummyAndValidate(request);
        Long id = dummyPlatformTenantRepository.insert(normalized);
        return dummyPlatformTenantRepository.findAll().stream()
                .filter(tenant -> tenant.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Dummy tenant not found after save: " + id));
    }

    @Transactional
    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public List<DummyPlatformTenantResponse> createDummyTenants(List<DummyPlatformTenantRequest> requests) {
        requireNonEmpty(requests, "At least one dummy tenant is required");
        List<DummyPlatformTenantRequest> normalized = requests.stream()
                .map(this::normalizeDummyAndValidate).toList();
        List<Long> ids = dummyPlatformTenantRepository.insertAll(normalized);
        Set<Long> createdIds = Set.copyOf(ids);
        return dummyPlatformTenantRepository.findAll().stream()
                .filter(tenant -> createdIds.contains(tenant.getId())).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public List<DummyPlatformTenantResponse> replaceDummyTenants(List<DummyPlatformTenantRequest> requests) {
        requireNonEmpty(requests, "At least one dummy tenant is required");
        List<DummyPlatformTenantRequest> normalized = requests.stream()
                .map(this::normalizeDummyAndValidate).toList();
        dummyPlatformTenantRepository.deleteAllAndResetIds();
        List<Long> ids = dummyPlatformTenantRepository.insertAll(normalized);
        Set<Long> createdIds = Set.copyOf(ids);
        return dummyPlatformTenantRepository.findAll().stream()
                .filter(tenant -> createdIds.contains(tenant.getId())).toList();
    }

    public List<DummyPlatformTenantResponse> getDummyTenants() {
        return dummyPlatformTenantRepository.findAll();
    }

    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public DummyPlatformTenantResponse updateDummyTenant(Long id, DummyPlatformTenantRequest request) {
        if (!dummyPlatformTenantRepository.exists(id)) {
            throw new IllegalArgumentException("Dummy tenant not found: " + id);
        }
        DummyPlatformTenantRequest normalized = normalizeDummyAndValidate(request);
        dummyPlatformTenantRepository.update(id, normalized);
        return dummyPlatformTenantRepository.findAll().stream()
                .filter(tenant -> tenant.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Dummy tenant not found after update: " + id));
    }

    @Transactional
    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public List<DummyPlatformTenantResponse> updateDummyTenants(List<DummyPlatformTenantUpdateRequest> requests) {
        requireNonEmpty(requests, "At least one dummy tenant update is required");
        Set<Long> ids = new HashSet<>();
        List<DummyPlatformTenantRequest> normalized = new ArrayList<>(requests.size());
        for (DummyPlatformTenantUpdateRequest request : requests) {
            if (request == null || request.getId() == null || request.getId() <= 0) {
                throw new IllegalArgumentException("Each dummy tenant update requires a positive id");
            }
            if (!ids.add(request.getId())) {
                throw new IllegalArgumentException("Duplicate dummy tenant id: " + request.getId());
            }
            normalized.add(normalizeDummyAndValidate(request));
        }
        for (Long id : ids) {
            if (!dummyPlatformTenantRepository.exists(id)) {
                throw new IllegalArgumentException("Dummy tenant not found: " + id);
            }
        }
        dummyPlatformTenantRepository.updateAll(requests.stream()
                .map(DummyPlatformTenantUpdateRequest::getId).toList(), normalized);
        return dummyPlatformTenantRepository.findAll().stream()
                .filter(tenant -> ids.contains(tenant.getId())).toList();
    }

    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public void deleteDummyTenant(Long id) {
        if (!dummyPlatformTenantRepository.exists(id)) {
            throw new IllegalArgumentException("Dummy tenant not found: " + id);
        }
        dummyPlatformTenantRepository.delete(id);
    }

    @Transactional
    @CacheEvict(cacheNames = { "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public void deleteDummyTenants(List<Long> ids) {
        requireNonEmpty(ids, "At least one dummy tenant id is required");
        Set<Long> uniqueIds = new HashSet<>();
        for (Long id : ids) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Dummy tenant ids must be positive");
            }
            if (!uniqueIds.add(id)) {
                throw new IllegalArgumentException("Duplicate dummy tenant id: " + id);
            }
        }
        for (Long id : uniqueIds) {
            if (!dummyPlatformTenantRepository.exists(id)) {
                throw new IllegalArgumentException("Dummy tenant not found: " + id);
            }
        }
        dummyPlatformTenantRepository.deleteAll(ids);
    }

    private void requireNonEmpty(List<?> values, String message) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    private DummyPlatformTenantRequest normalizeDummyAndValidate(DummyPlatformTenantRequest request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Dummy tenant name is required");
        }
        if (request.getOnlinePaymentEnabled() == null) {
            throw new IllegalArgumentException("onlinePaymentEnabled is required");
        }
        String utilityType = normalizeUtilityType(request.getUtilityType());
        validateUtilityType(utilityType);
        DummyPlatformTenantRequest normalized = new DummyPlatformTenantRequest();
        normalized.setName(request.getName().trim());
        normalized.setUtilityType(utilityType);
        normalized.setOnlinePaymentEnabled(request.getOnlinePaymentEnabled());
        return normalized;
    }

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public PlatformTenantResponse updateTenant(String identifier, PlatformTenantRequest request) {
        PlatformTenant existing = platformTenantRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + identifier));
        if (request.getUtilityType() == null || request.getUtilityType().isBlank()) {
            request.setUtilityType(existing.getUtilityType());
        }
        PlatformTenantRequest normalized = normalizeAndValidate(request);
        if (Boolean.TRUE.equals(normalized.getActive())) {
            validateSchemaExists(identifier.trim());
        }
        platformTenantRepository.update(identifier, normalized);
        return refreshAndFetch(identifier);
    }

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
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

    @CacheEvict(cacheNames = { "platformTenants", "platformOnlinePaymentTenants", "platformOnlinePaymentTenantsByUtilityType" }, allEntries = true)
    public List<String> refreshTenantRegistry() {
        List<String> tenantIdentifiers = platformTenantRepository.findActiveTenantIdentifiers();
        tenantProperties.updateCachedSchemas(tenantIdentifiers);
        return tenantIdentifiers;
    }

    @Cacheable(value = "platformOnlinePaymentTenantsByUtilityType", key = "#utilityType")
    public List<UtilityOnlinePaymentTenantResponse> getOnlinePaymentEnabledTenantsByUtilityType(String utilityType) {
        String normalizedType = normalizeUtilityType(utilityType);
        validateUtilityType(normalizedType);
        List<OnlinePaymentTenantResponse> tenants = new java.util.ArrayList<>(
                platformTenantRepository.findOnlinePaymentEnabledTenantsByUtilityType(normalizedType));
        tenants.forEach(tenant -> tenant.setDummy(false));
        tenants.addAll(dummyPlatformTenantRepository.findOnlinePaymentEnabled(normalizedType));
        return tenants.stream()
                .map(this::toUtilityOnlinePaymentTenantResponse)
                .toList();
    }

    private UtilityOnlinePaymentTenantResponse toUtilityOnlinePaymentTenantResponse(
            OnlinePaymentTenantResponse tenant) {
        UtilityOnlinePaymentTenantResponse response = new UtilityOnlinePaymentTenantResponse();
        response.setIdentifier(tenant.getIdentifier());
        response.setName(tenant.getName());
        response.setDummy(tenant.getDummy());
        return response;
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
        response.setUtilityType(tenant.getUtilityType());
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
        String utilityType = normalizeUtilityType(request.getUtilityType());
        validateUtilityType(utilityType);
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
        normalized.setUtilityType(normalizeUtilityType(request.getUtilityType()));
        normalized.setOnlinePaymentEnabled(Boolean.TRUE.equals(request.getOnlinePaymentEnabled()));
        normalized.setActive(request.getActive() == null || Boolean.TRUE.equals(request.getActive()));
        return normalized;
    }

    private String normalizeUtilityType(String utilityType) {
        if (utilityType == null || utilityType.isBlank()) {
            return DEFAULT_UTILITY_TYPE;
        }
        return utilityType.trim().toUpperCase(Locale.ROOT);
    }

    private void validateUtilityType(String utilityType) {
        if (!BIDDHUT.equals(utilityType) && !KHANEPANI.equals(utilityType)) {
            throw new IllegalArgumentException("utilityType must be BIDDHUT or KHANEPANI");
        }
    }

}
