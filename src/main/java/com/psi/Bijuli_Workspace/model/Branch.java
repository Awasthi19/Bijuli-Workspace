package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "branches")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 255)
    private String photo;

    @Column(length = 255)
    private String logo;

    @Column(length = 255)
    private String titlephoto;

    private String address;
    private String email;
    private String mobile;

    @Column(name = "pan_number", length = 50)
    private String panNumber;

    // POS Fields
    @Column(length = 255)
    private String receiptLogo;

    @Column(length = 500)
    private String footerNote;

    private String phoneNumber;

    private Boolean hasOfficeReceiptCopy;

    @Column(name = "vat_enabled")
    private Boolean vatEnabled = false;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getTitlephoto() {
        return titlephoto;
    }

    public void setTitlephoto(String titlephoto) {
        this.titlephoto = titlephoto;
    }

    public String getReceiptLogo() {
        return receiptLogo;
    }

    public void setReceiptLogo(String receiptLogo) {
        this.receiptLogo = receiptLogo;
    }

    public String getFooterNote() {
        return footerNote;
    }

    public void setFooterNote(String footerNote) {
        this.footerNote = footerNote;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Boolean getHasOfficeReceiptCopy() {
        return hasOfficeReceiptCopy;
    }

    public void setHasOfficeReceiptCopy(Boolean hasOfficeReceiptCopy) {
        this.hasOfficeReceiptCopy = hasOfficeReceiptCopy;
    }

    public Boolean getVatEnabled() {
        return vatEnabled;
    }

    public void setVatEnabled(Boolean vatEnabled) {
        this.vatEnabled = vatEnabled;
    }
}
