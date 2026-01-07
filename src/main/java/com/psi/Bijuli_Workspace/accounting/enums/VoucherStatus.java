package com.psi.Bijuli_Workspace.accounting.enums;

public enum VoucherStatus {
    DRAFT("Draft", "मस्यौदा"),
    POSTED("Posted", "पोस्ट गरिएको"),
    CANCELLED("Cancelled", "रद्द गरिएको");
    
    private final String englishName;
    private final String nepaliName;
    
    VoucherStatus(String englishName, String nepaliName) {
        this.englishName = englishName;
        this.nepaliName = nepaliName;
    }
    
    public String getEnglishName() {
        return englishName;
    }
    
    public String getNepaliName() {
        return nepaliName;
    }
}