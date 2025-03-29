package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_type")
public class CustomerType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerTypeName;
    private String ampereRating;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerTypeName() { return customerTypeName; }
    public void setCustomerTypeName(String customerTypeName) { this.customerTypeName = customerTypeName; }
    public String getAmpereRating() { return ampereRating; }
    public void setAmpereRating(String ampereRating) { this.ampereRating = ampereRating;   }
    
}
