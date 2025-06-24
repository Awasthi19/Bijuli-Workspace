package com.psi.Bijuli_Workspace.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_qr")
public class CustomerQR {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private String qrString;
    private String validationTraceId;
    private Integer amount;
    private LocalDate createdDate;
    private String status; // e.g., "PAID", "UNPAID"

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getQrString() {
        return qrString;
    }

    public void setQrString(String qrString) {
        this.qrString = qrString;
    }

    public String getValidationTraceId() {
        return validationTraceId;
    }

    public void setValidationTraceId(String validationTraceId) {
        this.validationTraceId = validationTraceId;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

// CREATE TABLE tenant2.customer_qr (
// id SERIAL PRIMARY KEY,
// customer_id BIGINT NOT NULL,
// qr_string TEXT,
// validation_trace_id TEXT,
// amount INTEGER,
// created_date DATE,
// status VARCHAR(20)
// );

