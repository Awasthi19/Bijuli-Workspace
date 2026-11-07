package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A manually maintained row in the IRD purchase account.
 *
 * Date and the main supplier/amount fields are required by the API request
 * validation; the remaining spreadsheet fields are optional.
 */
@Entity
@Table(name = "ird_purchase_register_entries")
public class IrdPurchaseRegisterEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entry_date", length = 50, nullable = false)
    private String date;

    @Column(name = "invoice_number", length = 100)
    private String invoiceNumber;

    @Column(name = "purchase_number", length = 60, nullable = false, updatable = false)
    private String purchaseNumber;

    @Column(name = "customs_declaration_number", length = 100)
    private String customsDeclarationNumber;

    @Column(name = "supplier_name", length = 255, nullable = false)
    private String supplierName;

    @Column(name = "supplier_pan", length = 50)
    private String supplierPan;

    @Column(name = "total_purchase_value", precision = 18, scale = 2, nullable = false)
    private BigDecimal totalPurchaseValue;

    @Column(name = "exempt_purchase_value", precision = 18, scale = 2)
    private BigDecimal exemptPurchaseValue;

    @Column(name = "taxable_purchase_value", precision = 18, scale = 2)
    private BigDecimal taxablePurchaseValue;

    @Column(name = "taxable_purchase_tax", precision = 18, scale = 2)
    private BigDecimal taxablePurchaseTax;

    @Column(name = "taxable_import_value", precision = 18, scale = 2)
    private BigDecimal taxableImportValue;

    @Column(name = "taxable_import_tax", precision = 18, scale = 2)
    private BigDecimal taxableImportTax;

    @Column(name = "capital_taxable_purchase_import_value", precision = 18, scale = 2)
    private BigDecimal capitalTaxablePurchaseImportValue;

    @Column(name = "capital_taxable_purchase_import_tax", precision = 18, scale = 2)
    private BigDecimal capitalTaxablePurchaseImportTax;

    @Column(name = "bs_year")
    private Integer bsYear;

    @Column(name = "bs_month")
    private Integer bsMonth;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getPurchaseNumber() { return purchaseNumber; }
    public void setPurchaseNumber(String purchaseNumber) { this.purchaseNumber = purchaseNumber; }
    public String getCustomsDeclarationNumber() { return customsDeclarationNumber; }
    public void setCustomsDeclarationNumber(String customsDeclarationNumber) { this.customsDeclarationNumber = customsDeclarationNumber; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getSupplierPan() { return supplierPan; }
    public void setSupplierPan(String supplierPan) { this.supplierPan = supplierPan; }
    public BigDecimal getTotalPurchaseValue() { return totalPurchaseValue; }
    public void setTotalPurchaseValue(BigDecimal totalPurchaseValue) { this.totalPurchaseValue = totalPurchaseValue; }
    public BigDecimal getExemptPurchaseValue() { return exemptPurchaseValue; }
    public void setExemptPurchaseValue(BigDecimal exemptPurchaseValue) { this.exemptPurchaseValue = exemptPurchaseValue; }
    public BigDecimal getTaxablePurchaseValue() { return taxablePurchaseValue; }
    public void setTaxablePurchaseValue(BigDecimal taxablePurchaseValue) { this.taxablePurchaseValue = taxablePurchaseValue; }
    public BigDecimal getTaxablePurchaseTax() { return taxablePurchaseTax; }
    public void setTaxablePurchaseTax(BigDecimal taxablePurchaseTax) { this.taxablePurchaseTax = taxablePurchaseTax; }
    public BigDecimal getTaxableImportValue() { return taxableImportValue; }
    public void setTaxableImportValue(BigDecimal taxableImportValue) { this.taxableImportValue = taxableImportValue; }
    public BigDecimal getTaxableImportTax() { return taxableImportTax; }
    public void setTaxableImportTax(BigDecimal taxableImportTax) { this.taxableImportTax = taxableImportTax; }
    public BigDecimal getCapitalTaxablePurchaseImportValue() { return capitalTaxablePurchaseImportValue; }
    public void setCapitalTaxablePurchaseImportValue(BigDecimal value) { this.capitalTaxablePurchaseImportValue = value; }
    public BigDecimal getCapitalTaxablePurchaseImportTax() { return capitalTaxablePurchaseImportTax; }
    public void setCapitalTaxablePurchaseImportTax(BigDecimal value) { this.capitalTaxablePurchaseImportTax = value; }
    public Integer getBsYear() { return bsYear; }
    public void setBsYear(Integer bsYear) { this.bsYear = bsYear; }
    public Integer getBsMonth() { return bsMonth; }
    public void setBsMonth(Integer bsMonth) { this.bsMonth = bsMonth; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
