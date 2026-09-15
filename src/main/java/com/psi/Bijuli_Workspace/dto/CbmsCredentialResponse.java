package com.psi.Bijuli_Workspace.dto;

public record CbmsCredentialResponse(Long id, String username, String pan,
        String password, String baseUrl, boolean active) { }
