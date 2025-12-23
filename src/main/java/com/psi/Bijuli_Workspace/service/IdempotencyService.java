package com.psi.Bijuli_Workspace.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.IdempotencyKey;
import com.psi.Bijuli_Workspace.repository.IdempotencyKeyRepository;

@Service
public class IdempotencyService {
    
    private final IdempotencyKeyRepository repository;
    
    public IdempotencyService(IdempotencyKeyRepository repository) {
        this.repository = repository;
    }
    
    /**
     * Try to claim an idempotency key. Returns true if claimed (first request).
     * Requires new transaction to ensure immediate commit.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean claimIdempotencyKey(String key, String requestPath) {
        try {
            IdempotencyKey idempotencyKey = new IdempotencyKey(key, requestPath);
            repository.save(idempotencyKey);
            return true; // Successfully claimed
        } catch (Exception e) {
            // Key already exists (duplicate request)
            return false;
        }
    }
    
    /**
     * Get cached response for duplicate request
     */
    @Transactional(readOnly = true)
    public Optional<IdempotencyKey> getCachedResponse(String key) {
        return repository.findById(key);
    }
    
    /**
     * Save response for future duplicate requests
     */
    @Transactional
    public void saveResponse(String key, int status, String responseBody) {
        repository.findById(key).ifPresent(idempotencyKey -> {
            idempotencyKey.setResponseStatus(status);
            idempotencyKey.setResponseBody(responseBody);
            repository.save(idempotencyKey);
        });
    }
    
    /**
     * Cleanup expired keys (run periodically)
     */
    @Transactional
    public void cleanupExpiredKeys() {
        repository.deleteExpiredKeys(LocalDateTime.now());
    }
}