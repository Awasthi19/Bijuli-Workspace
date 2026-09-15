package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.CbmsCredentialRequest;
import com.psi.Bijuli_Workspace.dto.CbmsCredentialResponse;
import com.psi.Bijuli_Workspace.service.CbmsCredentialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/cbms/credentials")
public class CbmsCredentialController {
    private final CbmsCredentialService service;
    public CbmsCredentialController(CbmsCredentialService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<CbmsCredentialResponse> get() {
        return ResponseEntity.of(Optional.ofNullable(service.get()));
    }

    @PostMapping
    public ResponseEntity<CbmsCredentialResponse> save(@RequestBody CbmsCredentialRequest request) {
        return ResponseEntity.ok(service.save(request));
    }

    @PatchMapping("/{id}/active")
    public ResponseEntity<CbmsCredentialResponse> setActive(@PathVariable Long id,
            @RequestParam boolean active) {
        return ResponseEntity.ok(service.setActive(id, active));
    }
}
