package com.psi.Bijuli_Workspace.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_qr")
public class CustomerQR {
    public enum QRStatus {
        PAID,
        UNPAID
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private String validationTraceId;
    private Integer amount;
    private LocalDate createdDate;

    @Enumerated(EnumType.STRING)
    private QRStatus status;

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

    public QRStatus getStatus() {
        return status;
    }

    public void setStatus(QRStatus status) {
        this.status = status;
    }
}



