package com.psi.Bijuli_Workspace.platform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.platform.dto.PlatformLoginRequest;
import com.psi.Bijuli_Workspace.platform.service.PlatformAuthService;

@RestController
@RequestMapping("/api/platform/auth")
public class PlatformAuthController {

    private final PlatformAuthService platformAuthService;

    public PlatformAuthController(PlatformAuthService platformAuthService) {
        this.platformAuthService = platformAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody PlatformLoginRequest request) {
        return ResponseEntity.ok(platformAuthService.login(request.getUsername(), request.getPassword()));
    }
}
