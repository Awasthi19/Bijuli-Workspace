package com.psi.Bijuli_Workspace.dto;

public class BranchResponse {
    private Long id;
    private String name;
    private String photo;
    private String logo;
    private String titlephoto;
    private String address;
    private String email;
    private String mobile;
    private String panNumber;
    private String footerNote;
    private String phoneNumber;
    private String receiptLogo;
    private Boolean hasOfficeReceiptCopy;
    private Boolean vatEnabled;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public String getTitlephoto() { return titlephoto; }
    public void setTitlephoto(String titlephoto) { this.titlephoto = titlephoto; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getPanNumber() { return panNumber; }
    public void setPanNumber(String panNumber) { this.panNumber = panNumber; }

    public String getFooterNote() { return footerNote; }
    public void setFooterNote(String footerNote) { this.footerNote = footerNote; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getReceiptLogo() { return receiptLogo; }
    public void setReceiptLogo(String receiptLogo) { this.receiptLogo = receiptLogo; }

    public Boolean getHasOfficeReceiptCopy() { return hasOfficeReceiptCopy; }
    public void setHasOfficeReceiptCopy(Boolean hasOfficeReceiptCopy) { this.hasOfficeReceiptCopy = hasOfficeReceiptCopy; }

    public Boolean getVatEnabled() { return vatEnabled; }
    public void setVatEnabled(Boolean vatEnabled) { this.vatEnabled = vatEnabled; }
}
