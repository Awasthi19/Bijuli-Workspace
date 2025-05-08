package com.psi.Bijuli_Workspace.dto.reportdto;

public class CollectionSummary {
    private String admin;
    private String totalAmount;

    // Constructor
    public CollectionSummary(String administrative, String amount) {
        this.admin = administrative;
        this.totalAmount = amount;
    }

    // Getters and Setters
    public String getAdmin() {
        return admin;
    }

    public void setAdmin(String admin) {
        this.admin = admin;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }
    
}
