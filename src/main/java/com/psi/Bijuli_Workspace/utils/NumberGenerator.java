package com.psi.Bijuli_Workspace.utils;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;

@Service
public class NumberGenerator {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ReceiptNumberRepository receiptNumberRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Generates a customer number in the format C-XXXX
     * where XXXX is a sequential number starting from 0001
     */
    public String generateCustomerNumber() {
        String latestNo = customerRepository.findLatestCustomerNo();
        int nextId = (latestNo != null) ? Integer.parseInt(latestNo.split("-")[1]) + 1 : 1;
        return "C-" + String.format("%04d", nextId);
    }

    /**
     * Generates a nibedanDartaNumber based on fiscal year
     * Format: N-(YY+57)/(YY+58)-XXX
     * where YY is the current year, and XXX is a sequential number (001-999, then
     * 1000, 1001, etc.)
     * XXX resets in each fiscal year
     * The fiscal year is considered to start from July 16 of the previous year to
     * July 15 of the current year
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
     * Generates a receipt number based on fiscal year and payment method
     * Format: R[P]-HA-XXXX
     * where P is first letter of payment method, HA is fiscal year code (8->H,
     * 1->A),
     * and XXXX is a sequential number starting from 0001 each fiscal year
     * Fiscal year starts from April 1 to March 31
     */
    // public ReceiptNumber generateReceiptNumber(String paymentMethod) {
    // BSDate today = BSDateConverter.getCurrentBSDate(); // Get current BS date

    // // Determine fiscal year (April 1 to March 31)
    // int fiscalYear = today.getBsMonth() >= 4 ? today.getBsYear() :
    // today.getBsYear() - 1;

    // // Convert last two digits of fiscal year to letters (8->H, 1->A)
    // String yearCode = convertYearToCode(fiscalYear);

    // // Get first letter of payment method
    // String paymentPrefix = paymentMethod != null && !paymentMethod.isEmpty()
    // ? paymentMethod.substring(0, 1).toUpperCase()
    // : "";

    // String prefix = "R" + paymentPrefix + "-" + yearCode + "-";

    // // Find the latest receipt number for this fiscal year and payment method
    // String latestNumber =
    // receiptNumberRepository.getLatestReceiptByPrefix(prefix);

    // int sequentialNumber = 1; // Default start with 0001

    // if (latestNumber != null && !latestNumber.isEmpty()) {
    // // Extract the sequential part
    // String sequentialPart = latestNumber.substring(latestNumber.lastIndexOf('-')
    // + 1);
    // try {
    // sequentialNumber = Integer.parseInt(sequentialPart) + 1;
    // } catch (NumberFormatException e) {
    // // If parsing fails, start with 0001
    // sequentialNumber = 1;
    // }
    // }

    // // Format the sequential number (always 4 digits)
    // String formattedNumber = String.format("%04d", sequentialNumber);

    // String newReceiptNumber = prefix + formattedNumber;

    // // Save to ReceiptNumber table
    // ReceiptNumber receiptNumberEntity = new ReceiptNumber(newReceiptNumber);
    // receiptNumberRepository.save(receiptNumberEntity);

    // return receiptNumberEntity;
    // }

    @Transactional
    public ReceiptNumber generateReceiptNumber(String paymentMethod) {

        BSDate today = BSDateConverter.getCurrentBSDate();

        int fiscalYear = today.getBsMonth() >= 4
                ? today.getBsYear()
                : today.getBsYear() - 1;

        String yearCode = convertYearToCode(fiscalYear);

        String paymentPrefix = paymentMethod != null && !paymentMethod.isEmpty()
                ? paymentMethod.substring(0, 1).toUpperCase()
                : "";

        String prefix = "R" + paymentPrefix + "-" + yearCode + "-";

        // EXACT MATCH to old logic
        String sequenceName = "tenant1.receipt_seq_" + fiscalYear + "_" + paymentPrefix;

        // Auto-create sequence if missing
        jdbcTemplate.execute(
                "CREATE SEQUENCE IF NOT EXISTS " + sequenceName + " START 1");

        Long nextVal = jdbcTemplate.queryForObject(
                "SELECT nextval('" + sequenceName + "')",
                Long.class);

        String receiptNumberStr = prefix + String.format("%04d", nextVal);

        ReceiptNumber receipt = new ReceiptNumber(receiptNumberStr);
        return receiptNumberRepository.save(receipt);
    }

    /**
     * Converts last two digits of year to letter codes (8->H, 1->A)
     */
    private String convertYearToCode(int year) {
        int lastTwoDigits = year % 100;
        int firstDigit = lastTwoDigits / 10;
        int secondDigit = lastTwoDigits % 10;

        return convertDigitToLetter(firstDigit) + convertDigitToLetter(secondDigit);
    }

    /**
     * Converts a single digit to corresponding letter (0->J, 1->A, 2->B, ..., 9->I)
     */
    private String convertDigitToLetter(int digit) {
        switch (digit) {
            case 0:
                return "J";
            case 1:
                return "A";
            case 2:
                return "B";
            case 3:
                return "C";
            case 4:
                return "D";
            case 5:
                return "E";
            case 6:
                return "F";
            case 7:
                return "G";
            case 8:
                return "H";
            case 9:
                return "I";
            default:
                return "";
        }
    }

    /**
     * Converts Gregorian year to approximate Nepali year
     * This is a simplified conversion (adds 57 years)
     */
    private int getNepaliYear(LocalDate gregorianDate) {
        return gregorianDate.getYear() + 57;
    }
}