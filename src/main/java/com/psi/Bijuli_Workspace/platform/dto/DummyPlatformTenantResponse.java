package com.psi.Bijuli_Workspace.platform.dto;

public class DummyPlatformTenantResponse {
    private Long id;
    private String identifier;
    private String name;
    private String utilityType;
    private boolean onlinePaymentEnabled;
    private boolean dummy = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUtilityType() { return utilityType; }
    public void setUtilityType(String utilityType) { this.utilityType = utilityType; }
    public boolean isOnlinePaymentEnabled() { return onlinePaymentEnabled; }
    public void setOnlinePaymentEnabled(boolean onlinePaymentEnabled) { this.onlinePaymentEnabled = onlinePaymentEnabled; }
    public boolean isDummy() { return dummy; }
}
