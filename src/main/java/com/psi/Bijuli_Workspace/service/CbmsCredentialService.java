package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CbmsCredentialRequest;
import com.psi.Bijuli_Workspace.dto.CbmsCredentialResponse;
import com.psi.Bijuli_Workspace.model.CbmsCredential;
import com.psi.Bijuli_Workspace.repository.CbmsCredentialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CbmsCredentialService {
    private final CbmsCredentialRepository repository;

    public CbmsCredentialService(CbmsCredentialRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CbmsCredentialResponse save(CbmsCredentialRequest request) {
        if (request == null || blank(request.username()) || blank(request.pan()) || blank(request.password())) {
            throw new IllegalArgumentException("username, PAN, and password are required");
        }

        // CBMS credentials are a singleton configuration. Reuse the existing row
        // so saving changes never creates another credential record.
        List<CbmsCredential> existingCredentials = repository.findAllByOrderByUpdatedAtDesc();
        CbmsCredential credential = existingCredentials.isEmpty()
                ? new CbmsCredential()
                : existingCredentials.get(0);
        if (existingCredentials.size() > 1) {
            repository.deleteAll(existingCredentials.subList(1, existingCredentials.size()));
        }

        credential.setUsername(request.username().trim());
        credential.setPan(request.pan().trim());
        credential.setPassword(request.password());
        credential.setBaseUrl(blank(request.baseUrl()) ? "https://cbapi.ird.gov.np" : request.baseUrl().trim());
        credential.setActive(request.active() == null || request.active());
        return toResponse(repository.save(credential));
    }

    public CbmsCredential getActive() {
        return repository.findFirstByActiveTrueOrderByUpdatedAtDesc()
                .orElseThrow(() -> new IllegalStateException("No active CBMS credentials configured"));
    }

    public CbmsCredentialResponse get() {
        return repository.findAllByOrderByUpdatedAtDesc().stream()
                .findFirst()
                .map(this::toResponse)
                .orElse(null);
    }

    @Transactional
    public CbmsCredentialResponse setActive(Long id, boolean active) {
        CbmsCredential credential = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("CBMS credential not found: " + id));
        if (active) {
            repository.findAll().forEach(existing -> { existing.setActive(false); repository.save(existing); });
        }
        credential.setActive(active);
        return toResponse(repository.save(credential));
    }

    private CbmsCredentialResponse toResponse(CbmsCredential c) {
        return new CbmsCredentialResponse(c.getId(), c.getUsername(), c.getPan(), c.getPassword(), c.getBaseUrl(), c.isActive());
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
}
