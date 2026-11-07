package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** A compact, append-only record of the business actions shown in the audit screen. */
@Entity
@Table(name = "audit_trail")
@Immutable
public class AuditTrail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "date_bs", nullable = false, length = 10)
    private String dateBs;
    @Column(nullable = false, length = 40)
    private String action;
    @Column(name = "user_id", length = 150)
    private String userId;
    @Column(name = "document_number", length = 100)
    private String documentNumber;
    @Column(precision = 18, scale = 2)
    private BigDecimal amount;
    @Column(name = "customer_name", length = 255)
    private String customerName;
    @Column(name = "customer_pan", length = 50)
    private String customerPan;
    @Column(name = "customer_no", length = 100)
    private String customerNo;

    public Long getId() { return id; }
    public String getDateBs() { return dateBs; }
    public void setDateBs(String dateBs) { this.dateBs = dateBs; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPan() { return customerPan; }
    public void setCustomerPan(String customerPan) { this.customerPan = customerPan; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
}
