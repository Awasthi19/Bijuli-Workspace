package com.psi.Bijuli_Workspace.accounting.enums;

public enum AccountType {
    ASSET("सम्पत्ति", "Asset", 4),
    LIABILITY("दायित्व", "Liability", 5),
    INCOME("आम्दानी", "Income", 3),
    EXPENSE("खर्च", "Expense", 2);
    
    private final String nepaliName;
    private final String englishName;
    private final int defaultFormNo;
    
    AccountType(String nepaliName, String englishName, int defaultFormNo) {
        this.nepaliName = nepaliName;
        this.englishName = englishName;
        this.defaultFormNo = defaultFormNo;
    }
    
    public String getNepaliName() {
        return nepaliName;
    }
    
    public String getEnglishName() {
        return englishName;
    }
    
    public int getDefaultFormNo() {
        return defaultFormNo;
    }
}