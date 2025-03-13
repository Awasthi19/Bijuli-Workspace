package com.psi.Bijuli_Workspace.dto;

import java.util.List;

import com.psi.Bijuli_Workspace.model.Customer;

public class SearchResponse {
    private String message;
    private List<Customer> customers;

    public SearchResponse(String message, List<Customer> customers) {
        this.message = message;
        this.customers = customers;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }
} 