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

/** A manually maintained row in the IRD purchase return account. */
@Entity
@Table(name = "ird_purchase_return_register_entries")
public class IrdPurchaseReturnRegisterEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entry_date", length = 50, nullable = false)
    private String date;

    @Column(name = "invoice_number", length = 100)
    private String invoiceNumber;

    @Column(name = "purchase_return_number", length = 60, nullable = false, updatable = false)
    private String purchaseReturnNumber;

    @Column(name = "customs_declaration_number", length = 100)
    private String customsDeclarationNumber;

    @Column(name = "supplier_name", length = 255, nullable = false)
    private String supplierName;

    @Column(name = "supplier_pan", length = 50)
    private String supplierPan;

    @Column(name = "returned_goods_or_services_description", length = 1000)
    private String returnedGoodsOrServicesDescription;

    @Column(precision = 18, scale = 3)
    private BigDecimal quantity;

    @Column(length = 50)
    private String unit;

    @Column(name = "total_return_value", precision = 18, scale = 2, nullable = false)
    private BigDecimal totalReturnValue;

    @Column(name = "exempt_return_value", precision = 18, scale = 2)
    private BigDecimal exemptReturnValue;

    @Column(name = "taxable_return_value", precision = 18, scale = 2)
    private BigDecimal taxableReturnValue;

    @Column(name = "taxable_return_tax", precision = 18, scale = 2)
    private BigDecimal taxableReturnTax;

    @Column(name = "taxable_import_return_value", precision = 18, scale = 2)
    private BigDecimal taxableImportReturnValue;

    @Column(name = "taxable_import_return_tax", precision = 18, scale = 2)
    private BigDecimal taxableImportReturnTax;

    @Column(name = "capital_taxable_return_value", precision = 18, scale = 2)
    private BigDecimal capitalTaxableReturnValue;

    @Column(name = "capital_taxable_return_tax", precision = 18, scale = 2)
    private BigDecimal capitalTaxableReturnTax;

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
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getPurchaseReturnNumber() { return purchaseReturnNumber; }
    public void setPurchaseReturnNumber(String purchaseReturnNumber) { this.purchaseReturnNumber = purchaseReturnNumber; }
    public String getCustomsDeclarationNumber() { return customsDeclarationNumber; }
    public void setCustomsDeclarationNumber(String value) { this.customsDeclarationNumber = value; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getSupplierPan() { return supplierPan; }
    public void setSupplierPan(String supplierPan) { this.supplierPan = supplierPan; }
    public String getReturnedGoodsOrServicesDescription() { return returnedGoodsOrServicesDescription; }
    public void setReturnedGoodsOrServicesDescription(String value) { this.returnedGoodsOrServicesDescription = value; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getTotalReturnValue() { return totalReturnValue; }
    public void setTotalReturnValue(BigDecimal value) { this.totalReturnValue = value; }
    public BigDecimal getExemptReturnValue() { return exemptReturnValue; }
    public void setExemptReturnValue(BigDecimal value) { this.exemptReturnValue = value; }
    public BigDecimal getTaxableReturnValue() { return taxableReturnValue; }
    public void setTaxableReturnValue(BigDecimal value) { this.taxableReturnValue = value; }
    public BigDecimal getTaxableReturnTax() { return taxableReturnTax; }
    public void setTaxableReturnTax(BigDecimal value) { this.taxableReturnTax = value; }
    public BigDecimal getTaxableImportReturnValue() { return taxableImportReturnValue; }
    public void setTaxableImportReturnValue(BigDecimal value) { this.taxableImportReturnValue = value; }
    public BigDecimal getTaxableImportReturnTax() { return taxableImportReturnTax; }
    public void setTaxableImportReturnTax(BigDecimal value) { this.taxableImportReturnTax = value; }
    public BigDecimal getCapitalTaxableReturnValue() { return capitalTaxableReturnValue; }
    public void setCapitalTaxableReturnValue(BigDecimal value) { this.capitalTaxableReturnValue = value; }
    public BigDecimal getCapitalTaxableReturnTax() { return capitalTaxableReturnTax; }
    public void setCapitalTaxableReturnTax(BigDecimal value) { this.capitalTaxableReturnTax = value; }
    public Integer getBsYear() { return bsYear; }
    public void setBsYear(Integer bsYear) { this.bsYear = bsYear; }
    public Integer getBsMonth() { return bsMonth; }
    public void setBsMonth(Integer bsMonth) { this.bsMonth = bsMonth; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
