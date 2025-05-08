package com.psi.Bijuli_Workspace.utils; 

public class BSDate {
    private final int bsDay;
    private final int bsMonth;
    private final int bsYear;

    public BSDate(int bsDay, int bsMonth, int bsYear) {
        this.bsDay = bsDay;
        this.bsMonth = bsMonth;
        this.bsYear = bsYear;
    }

    public int getBsDay() {
        return bsDay;
    }

    public int getBsMonth() {
        return bsMonth;
    }

    public int getBsYear() {
        return bsYear;
    }
}