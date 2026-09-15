package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.AuditTrailFilterOptions;
import com.psi.Bijuli_Workspace.model.AuditTrail;
import com.psi.Bijuli_Workspace.repository.AuditTrailRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditTrailService {
    private final AuditTrailRepository repository;

    public AuditTrailService(AuditTrailRepository repository) {
        this.repository = repository;
    }

    public void record(String entityType, Long entityId, String action, String userId,
            String invoiceNumber, boolean success, String oldValue, String newValue, String metadata) {
        AuditTrail audit = new AuditTrail();
        audit.setEntityType(entityType);
        audit.setEntityId(entityId);
        audit.setAction(action);
        audit.setUserId(userId);
        audit.setInvoiceNumber(invoiceNumber);
        audit.setTimestamp(LocalDateTime.now());
        audit.setSuccess(success);
        audit.setOldValue(oldValue);
        audit.setNewValue(newValue);
        audit.setMetadata(metadata);
        repository.save(audit);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(String entityType, Long entityId, String action, String userId,
            String invoiceNumber, String errorMessage, String metadata) {
        AuditTrail audit = new AuditTrail();
        audit.setEntityType(entityType);
        audit.setEntityId(entityId);
        audit.setAction(action);
        audit.setUserId(userId);
        audit.setInvoiceNumber(invoiceNumber);
        audit.setTimestamp(LocalDateTime.now());
        audit.setSuccess(false);
        audit.setErrorMessage(errorMessage == null ? "Unknown failure" : errorMessage.substring(0, Math.min(2000, errorMessage.length())));
        audit.setMetadata(metadata);
        repository.save(audit);
    }

    public Page<AuditTrail> search(LocalDateTime from, LocalDateTime to, String userId,
            String action, String entityType, Boolean success, String invoiceNumber, Pageable pageable) {
        return repository.search(from, to, userId, action, entityType, success, invoiceNumber, pageable);
    }

    @Transactional(readOnly = true)
    public AuditTrailFilterOptions filterOptions() {
        return new AuditTrailFilterOptions(
                repository.findDistinctActions(),
                repository.findDistinctEntityTypes(),
                repository.findDistinctUserIds(),
                repository.findDistinctInvoiceNumbers(),
                repository.findDistinctSuccessValues());
    }
}
