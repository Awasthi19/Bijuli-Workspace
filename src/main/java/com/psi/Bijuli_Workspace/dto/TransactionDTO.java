package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import com.psi.Bijuli_Workspace.utils.BSDate;

public class TransactionDTO {
    private BSDate date;
    private String description;
    private BigDecimal amount;
    private String reference;
    
    // Constructor
    public TransactionDTO() {
        // Default constructor
    }
    public TransactionDTO(BSDate date, String description, BigDecimal amount, String reference) {
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.reference = reference;
    }
    
    // Getters and setters
    public BSDate getDate() { return date; }
    public void setDate(BSDate date) { this.date = date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}