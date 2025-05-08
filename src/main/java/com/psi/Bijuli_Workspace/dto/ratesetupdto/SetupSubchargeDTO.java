package com.psi.Bijuli_Workspace.dto.ratesetupdto;

import java.math.BigDecimal;

public class SetupSubchargeDTO {
    private Long id;
    private String name;
    private BigDecimal amount;
    private Long setupChargeId;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getSetupChargeId() {
        return setupChargeId;
    }

    public void setSetupChargeId(Long setupChargeId) {
        this.setupChargeId = setupChargeId;
    }
}