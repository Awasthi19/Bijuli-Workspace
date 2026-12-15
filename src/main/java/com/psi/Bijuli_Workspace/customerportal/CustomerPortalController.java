package com.psi.Bijuli_Workspace.customerportal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Dashboard;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.LoginRequest;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.LoginResponse;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Profile;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Statement;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer")
public class CustomerPortalController {
    private final CustomerPortalService service;

    public CustomerPortalController(CustomerPortalService service) {
        this.service = service;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(service.login(request));
    }

    @GetMapping("/me")
    public Profile profile(@AuthenticationPrincipal CustomerPrincipal principal) {
        return service.profile(principal);
    }

    @GetMapping("/dashboard")
    public Dashboard dashboard(@AuthenticationPrincipal CustomerPrincipal principal) {
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .build().toUriString();
        return service.dashboard(principal, baseUrl);
    }

    @GetMapping("/statement")
    public Statement statement(@AuthenticationPrincipal CustomerPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.statement(principal, page, size);
    }

}
