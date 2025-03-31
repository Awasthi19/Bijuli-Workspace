// CustomerTypeDTO.java
package com.psi.Bijuli_Workspace.dto;

public class CustomerTypeDTO {
    private Long id;
    // Add only the fields you want to expose
    // For example:
    private String customerTypeName;
    
    // Constructors
    public CustomerTypeDTO() {}
    
    public CustomerTypeDTO(Long id, String customerTypeName) {
        this.id = id;
        this.customerTypeName = customerTypeName;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerTypeName() { return customerTypeName; }
    public void setCustomerTypeName(String customerTypeName) { this.customerTypeName = customerTypeName; }
}


