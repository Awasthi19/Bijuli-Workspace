package com.psi.Bijuli_Workspace.platform.dto;

public class PlatformTenantBillingAlertRequest {
    private Boolean enabled;
    private String message;

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
