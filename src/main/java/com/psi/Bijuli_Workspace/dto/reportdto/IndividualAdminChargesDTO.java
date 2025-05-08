package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class IndividualAdminChargesDTO {
    private BigDecimal amount;
    private String Description;

    // Getters and Setters
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    public String getDescription() {
        return Description;
    }
    public void setDescription(String description) {
        Description = description;
    }

    // Constructor
    public IndividualAdminChargesDTO(BigDecimal amount, String description) {
        this.amount = amount;
        Description = description;
    }
}
