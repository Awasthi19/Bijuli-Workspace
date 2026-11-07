package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.AuditTrailResponse;
import com.psi.Bijuli_Workspace.dto.AuditTrailFilterOptions;
import com.psi.Bijuli_Workspace.enums.AuditAction;
import com.psi.Bijuli_Workspace.model.AuditTrail;
import com.psi.Bijuli_Workspace.repository.AuditTrailRepository;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class AuditTrailService {
    private static final ZoneId NEPAL = ZoneId.of("Asia/Kathmandu");
    private final AuditTrailRepository repository;

    public AuditTrailService(AuditTrailRepository repository) {
        this.repository = repository;
    }

    /** Writes one of the seven explicitly supported business actions. */
    @Transactional
    public void record(AuditAction action, String userId, String documentNumber,
            BigDecimal amount, String customerName, String customerPan, String customerNo) {
        LocalDate today = LocalDate.now(NEPAL);
        AuditTrail audit = new AuditTrail();
        audit.setDateBs(BSDateConverter.convertADToBSString(today));
        audit.setAction(action.name());
        audit.setUserId(userId);
        audit.setDocumentNumber(documentNumber);
        audit.setAmount(amount);
        audit.setCustomerName(customerName);
        audit.setCustomerPan(customerPan);
        audit.setCustomerNo(customerNo);
        repository.save(audit);
    }

    @Transactional(readOnly = true)
    public AuditTrailFilterOptions filterOptions() {
        return new AuditTrailFilterOptions(repository.findDistinctActions(),
                repository.findDistinctUserIds());
    }

    @Transactional(readOnly = true)
    public Page<AuditTrailResponse> search(LocalDate from, LocalDate to, String userId,
            String action, String search, Pageable pageable) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from must be on or before to");
        }
        String fromBs = from == null ? null : BSDateConverter.convertADToBSString(from);
        String toBs = to == null ? null : BSDateConverter.convertADToBSString(to);
        if (action != null && !action.isBlank()) {
            AuditAction.require(action);
        }
        return repository.search(fromBs, toBs, userId, action, search, pageable)
                .map(this::toResponse);
    }

    private AuditTrailResponse toResponse(AuditTrail audit) {
        return new AuditTrailResponse(audit.getDateBs(), audit.getAction(), audit.getUserId(),
                audit.getDocumentNumber(), audit.getAmount(), audit.getCustomerName(),
                audit.getCustomerPan(), audit.getCustomerNo());
    }
}
