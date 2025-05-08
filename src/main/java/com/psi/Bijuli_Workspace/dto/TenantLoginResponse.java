package com.psi.Bijuli_Workspace.dto;

public class TenantLoginResponse {
    private String token;
    private Long tenantId;

    public TenantLoginResponse(String token, Long tenantId) {
        this.token = token;
        this.tenantId = tenantId;
    }

    public String getToken() {
        return token;
    }

    public Long getTenantId() {
        return tenantId;
    }
}
