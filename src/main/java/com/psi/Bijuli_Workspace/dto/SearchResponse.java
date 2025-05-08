package com.psi.Bijuli_Workspace.dto;

import java.util.List;

import com.psi.Bijuli_Workspace.model.Customer;

public class SearchResponse {
    private String message;
    private List<Customer> customers;
    private int totalPages;
    private long totalElements;

    public SearchResponse(String message, List<Customer> customers, int totalPages, long totalElements) {
        this.message = message;
        this.customers = customers;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
    }

    // Getters and setters
    public String getMessage() { return message; }
    public List<Customer> getCustomers() { return customers; }
    public int getTotalPages() { return totalPages; }
    public long getTotalElements() { return totalElements; }
    
}