package com.psi.Bijuli_Workspace;

import com.psi.Bijuli_Workspace.dto.CbmsCredentialRequest;
import com.psi.Bijuli_Workspace.model.CbmsCredential;
import com.psi.Bijuli_Workspace.repository.CbmsCredentialRepository;
import com.psi.Bijuli_Workspace.service.CbmsCredentialService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CbmsCredentialServiceTest {
    @Mock CbmsCredentialRepository repository;
    @InjectMocks CbmsCredentialService service;

    @Test
    void savingCredentialsUpdatesTheExistingSingletonRow() {
        CbmsCredential existing = new CbmsCredential();
        when(repository.findAllByOrderByUpdatedAtDesc()).thenReturn(List.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        service.save(new CbmsCredentialRequest(
                "user", "123456789", "secret", "https://cbapi.ird.gov.np", true));

        service.save(new CbmsCredentialRequest(
                "updated-user", "987654321", "updated-secret", "https://cbapi.ird.gov.np", true));

        assertEquals("updated-user", existing.getUsername());
        assertEquals("987654321", existing.getPan());
        assertEquals("updated-secret", existing.getPassword());
        verify(repository, times(2)).save(existing);
        verify(repository, never()).deleteAll(anyList());
    }
}
