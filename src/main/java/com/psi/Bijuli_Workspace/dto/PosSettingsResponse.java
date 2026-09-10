package com.psi.Bijuli_Workspace.dto;

public class PosSettingsResponse {
    private Long branchId;
    private String branchName;
    private String receiptLogo;
    private String footerNote;
    private String phoneNumber;
    private Boolean vatEnabled;

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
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

    public Boolean getVatEnabled() {
        return vatEnabled;
    }

    public void setVatEnabled(Boolean vatEnabled) {
        this.vatEnabled = vatEnabled;
    }
}