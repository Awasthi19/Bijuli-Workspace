package com.psi.Bijuli_Workspace.dto;

public record CbmsCredentialRequest(String username, String pan, String password,
        String baseUrl, Boolean active) { }
