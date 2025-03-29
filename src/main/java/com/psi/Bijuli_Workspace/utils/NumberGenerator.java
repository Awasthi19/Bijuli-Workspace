package com.psi.Bijuli_Workspace.utils;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;

@Service
public class NumberGenerator {

    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    /**
     * Generates a customer number in the format C-XXXX
     * where XXXX is a sequential number starting from 0001
     */
    public String generateCustomerNumber() {
        Long latestId = customerRepository.findMaxId();
        int nextId = (latestId != null) ? latestId.intValue() + 1 : 1;
        return "C-" + String.format("%04d", nextId);
    }
    
    /**
     * Generates a nibedanDartaNumber based on fiscal year
     * Format: N-(YY+57)/(YY+58)-XXX
     * where YY is the current year, and XXX is a sequential number (001-999, then 1000, 1001, etc.)
     * XXX resets in each fiscal year
     * The fiscal year is considered to start from July 16 of the previous year to July 15 of the current year
     */
    public String generateNibedanDartaNumber() {
        LocalDate today = LocalDate.now();
        int nepaliYear = getNepaliYear(today);
        
        // Get the current fiscal year (if after July 15, it's the next fiscal year)
        boolean isAfterJuly15 = today.getMonthValue() > 7 || 
                               (today.getMonthValue() == 7 && today.getDayOfMonth() > 15);
        
        int fiscalYear = isAfterJuly15 ? nepaliYear : nepaliYear - 1;
        
        String fiscalYearPrefix = "N-" + fiscalYear + "/" + (fiscalYear + 1) + "-";
        
        // Find the latest nibedanDartaNumber for this fiscal year
        String latestNumber = customerRepository.findLatestNibedanDartaNumberByPrefix(fiscalYearPrefix);
        
        int sequentialNumber = 1; // Default start with 001
        
        if (latestNumber != null && !latestNumber.isEmpty()) {
            // Extract the sequential part
            String sequentialPart = latestNumber.substring(latestNumber.lastIndexOf('-') + 1);
            try {
                sequentialNumber = Integer.parseInt(sequentialPart) + 1;
            } catch (NumberFormatException e) {
                // If parsing fails, start with 001
                sequentialNumber = 1;
            }
        }
        
        // Format: use 3 digits for numbers < 1000, otherwise just the number
        String formattedNumber = sequentialNumber < 1000 
            ? String.format("%03d", sequentialNumber) 
            : String.valueOf(sequentialNumber);
            
        return fiscalYearPrefix + formattedNumber;
    }
    
    /**
     * Generates a receipt number based on fiscal year
     * Format: R-(YY+57)/(YY+58)-XXX
     * where YY is the current year, and XXX is a sequential number (001-999, then 1000, 1001, etc.)
     * XXX resets in each fiscal year
     * The fiscal year is considered to start from July 16 of the previous year to July 15 of the current year
     */
    public String generateReceiptNumber() {
        LocalDate today = LocalDate.now();
        int nepaliYear = getNepaliYear(today);
        
        // Get the current fiscal year (if after July 15, it's the next fiscal year)
        boolean isAfterJuly15 = today.getMonthValue() > 7 || 
                               (today.getMonthValue() == 7 && today.getDayOfMonth() > 15);
        
        int fiscalYear = isAfterJuly15 ? nepaliYear : nepaliYear - 1;
        
        String fiscalYearPrefix = "R-" + fiscalYear + "/" + (fiscalYear + 1) + "-";
        
        // Find the latest receipt number for this fiscal year
        String latestNumber = ledgerEntryRepository.findLatestReceiptNumberByPrefix(fiscalYearPrefix);
        
        int sequentialNumber = 1; // Default start with 001
        
        if (latestNumber != null && !latestNumber.isEmpty()) {
            // Extract the sequential part
            String sequentialPart = latestNumber.substring(latestNumber.lastIndexOf('-') + 1);
            try {
                sequentialNumber = Integer.parseInt(sequentialPart) + 1;
            } catch (NumberFormatException e) {
                // If parsing fails, start with 001
                sequentialNumber = 1;
            }
        }
        
        // Format: use 3 digits for numbers < 1000, otherwise just the number
        String formattedNumber = sequentialNumber < 1000 
            ? String.format("%03d", sequentialNumber) 
            : String.valueOf(sequentialNumber);
            
        return fiscalYearPrefix + formattedNumber;
    }
    
    /**
     * Converts Gregorian year to approximate Nepali year
     * This is a simplified conversion (adds 57 years)
     */
    private int getNepaliYear(LocalDate gregorianDate) {
        return gregorianDate.getYear() + 57;
    }
}
