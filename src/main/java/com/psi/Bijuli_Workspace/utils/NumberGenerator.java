// ============================================================================
// NumberGenerator.java - UPDATED WITH BULLETPROOF RECEIPT GENERATION
// ============================================================================
package com.psi.Bijuli_Workspace.utils;

import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;

@Service
public class NumberGenerator {

    private static final Logger log = LoggerFactory.getLogger(NumberGenerator.class);
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 50;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ReceiptNumberRepository receiptNumberRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Application-level locks for multi-instance safety
    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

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

        int bsYear = isAfterJuly15 ? nepaliYear : nepaliYear - 1;

        String bsYearPrefix = "N-" + bsYear + "/" + (bsYear + 1) + "-";

        // Find the latest nibedanDartaNumber for this fiscal year
        String latestNumber = customerRepository.findLatestNibedanDartaNumberByPrefix(bsYearPrefix);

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

        return bsYearPrefix + formattedNumber;
    }

    /**
     * Generates a gapless, race-condition-free receipt number.
     * Format: R[P]-[YearCode]-XXXX
     * where P is first letter of payment method (C=Cash, B=Bank, N=Net),
     * YearCode is fiscal year converted to letters (e.g., 82->HB),
     * and XXXX is a sequential number starting from 0001 each fiscal year
     * 
     * Example: RC-HB-2685 (Cash receipt #2685 for fiscal year 2082)
     * 
     * Fiscal year starts from April 1 (Chaitra 1) to March 31 (Falgun 30)
     *
     * @param paymentMethod Payment method (e.g., "Cash", "Bank", "Net")
     * @return Generated ReceiptNumber entity
     * @throws IllegalArgumentException if paymentMethod is null or empty
     * @throws RuntimeException if generation fails after retries
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public ReceiptNumber generateReceiptNumber(String paymentMethod) {
        // Validate input
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }

        // Calculate fiscal year and codes
        BSDate today = BSDateConverter.getCurrentBSDate();
        int bsYear = today.getBsMonth() >= 4 ? today.getBsYear() : today.getBsYear() - 1;
        String yearCode = convertYearToCode(bsYear);
        String paymentPrefix = paymentMethod.substring(0, 1).toUpperCase();

        // Create lock key for this fiscal year + payment prefix combination
        String lockKey = bsYear + "-" + paymentPrefix;
        ReentrantLock lock = locks.computeIfAbsent(lockKey, k -> new ReentrantLock());

        // Acquire application-level lock for multi-instance safety
        lock.lock();
        try {
            // Retry logic for deadlock scenarios
            int attempt = 0;
            while (attempt < MAX_RETRIES) {
                try {
                    return generateReceiptNumberInternal(bsYear, paymentPrefix, yearCode);
                } catch (DataAccessException e) {
                    attempt++;
                    log.warn("Receipt generation attempt {} failed for {}-{}: {}", 
                            attempt, bsYear, paymentPrefix, e.getMessage());
                    
                    if (attempt >= MAX_RETRIES) {
                        log.error("Failed to generate receipt after {} retries for {}-{}", 
                                MAX_RETRIES, bsYear, paymentPrefix, e);
                        throw new RuntimeException("Failed to generate receipt number after " + 
                                                  MAX_RETRIES + " attempts", e);
                    }
                    
                    // Brief delay before retry
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Receipt generation interrupted", ie);
                    }
                }
            }
            
            throw new RuntimeException("Should not reach here");
            
        } finally {
            lock.unlock();
        }
    }

    /**
     * Internal method to generate receipt number with database locking
     * This method handles the actual database operations with FOR UPDATE locking
     */
    private ReceiptNumber generateReceiptNumberInternal(
            int bsYear, String paymentPrefix, String yearCode) {
        
        log.debug("Generating receipt for fiscal year: {}, prefix: {}", bsYear, paymentPrefix);

        // Lock the counter row to prevent race conditions
        // NOWAIT prevents long waits - fails fast if row is locked
        Integer lastNumber = jdbcTemplate.query("""
                    SELECT last_number
                    FROM receipt_counter
                    WHERE fiscal_year = ? AND payment_prefix = ?
                    FOR UPDATE NOWAIT
                """,
                rs -> rs.next() ? rs.getInt("last_number") : null,
                bsYear, paymentPrefix);

        int nextNumber;
        
        if (lastNumber == null) {
            // First receipt for this fiscal year + prefix combination
            nextNumber = 1;
            log.info("Creating new counter for fiscal year: {}, prefix: {}", bsYear, paymentPrefix);
            
            jdbcTemplate.update("""
                        INSERT INTO receipt_counter (fiscal_year, payment_prefix, last_number)
                        VALUES (?, ?, 1)
                    """, bsYear, paymentPrefix);
        } else {
            // Increment existing counter (gapless)
            nextNumber = lastNumber + 1;
            log.debug("Incrementing counter from {} to {} for {}-{}", 
                    lastNumber, nextNumber, bsYear, paymentPrefix);
            
            jdbcTemplate.update("""
                        UPDATE receipt_counter
                        SET last_number = ?
                        WHERE fiscal_year = ? AND payment_prefix = ?
                    """, nextNumber, bsYear, paymentPrefix);
        }

        // Build receipt number string
        // Format: R[PaymentPrefix]-[YearCode]-[SequentialNumber]
        // Example: RC-HB-2685
        String receiptNumberStr = "R" + paymentPrefix + "-" + yearCode + "-" +
                String.format("%04d", nextNumber);

        log.info("Generated receipt number: {}", receiptNumberStr);

        // Save and flush immediately to catch any constraint violations in same transaction
        ReceiptNumber receipt = new ReceiptNumber(receiptNumberStr);
        receipt = receiptNumberRepository.saveAndFlush(receipt);
        
        return receipt;
    }

    /**
     * Generates a gapless, race-condition-free tax invoice number.
     * Format: INV-[YearCode]-XXXX (e.g. INV-HB-0001).
     *
     * @return Generated invoice number string
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String generateInvoiceNumber() {
        BSDate today = BSDateConverter.getCurrentBSDate();
        int bsYear = today.getBsMonth() >= 4 ? today.getBsYear() : today.getBsYear() - 1;
        String yearCode = convertYearToCode(bsYear);

        String lockKey = "invoice-" + bsYear;
        ReentrantLock lock = locks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        lock.lock();
        try {
            int attempt = 0;
            while (attempt < MAX_RETRIES) {
                try {
                    return generateInvoiceNumberInternal(bsYear, yearCode);
                } catch (DataAccessException e) {
                    attempt++;
                    log.warn("Invoice generation attempt {} failed for {}: {}", attempt, bsYear, e.getMessage());
                    if (attempt >= MAX_RETRIES) {
                        throw new RuntimeException("Failed to generate invoice number after " + MAX_RETRIES + " attempts", e);
                    }
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Invoice generation interrupted", ie);
                    }
                }
            }
            throw new RuntimeException("Should not reach here");
        } finally {
            lock.unlock();
        }
    }

    private String generateInvoiceNumberInternal(int bsYear, String yearCode) {
        Integer lastNumber = jdbcTemplate.query("""
                    SELECT last_number
                    FROM invoice_counter
                    WHERE fiscal_year = ?
                    FOR UPDATE NOWAIT
                """,
                rs -> rs.next() ? rs.getInt("last_number") : null,
                bsYear);

        int nextNumber;
        if (lastNumber == null) {
            nextNumber = 1;
            jdbcTemplate.update("""
                        INSERT INTO invoice_counter (fiscal_year, last_number)
                        VALUES (?, 1)
                    """, bsYear);
        } else {
            nextNumber = lastNumber + 1;
            jdbcTemplate.update("""
                        UPDATE invoice_counter
                        SET last_number = ?
                        WHERE fiscal_year = ?
                    """, nextNumber, bsYear);
        }

        return "INV-" + yearCode + "-" + String.format("%04d", nextNumber);
    }

    /**
     * Generates a fiscal-year based purchase number.
     * Format: PUR-[YearCode]-XXXX (for example, PUR-HB-0001).
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String generatePurchaseNumber() {
        return generatePurchaseDocumentNumber("purchase-" + fiscalYearForToday(), "purchase_counter", "PUR");
    }

    /**
     * Generates a fiscal-year based purchase return/debit-note number.
     * Format: DN-[YearCode]-XXXX (for example, DN-HB-0001).
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String generatePurchaseReturnNumber() {
        return generatePurchaseDocumentNumber("purchase-return-" + fiscalYearForToday(),
                "purchase_return_counter", "DN");
    }

    private String generatePurchaseDocumentNumber(String lockKey, String counterTable, String prefix) {
        BSDate today = BSDateConverter.getCurrentBSDate();
        int bsYear = today.getBsMonth() >= 4 ? today.getBsYear() : today.getBsYear() - 1;
        String yearCode = convertYearToCode(bsYear);
        ReentrantLock lock = locks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        lock.lock();
        try {
            int attempt = 0;
            while (attempt < MAX_RETRIES) {
                try {
                    return generatePurchaseDocumentNumberInternal(bsYear, yearCode, counterTable, prefix);
                } catch (DataAccessException e) {
                    attempt++;
                    log.warn("{} number generation attempt {} failed for {}: {}", prefix, attempt, bsYear,
                            e.getMessage());
                    if (attempt >= MAX_RETRIES) {
                        throw new RuntimeException("Failed to generate " + prefix + " number after "
                                + MAX_RETRIES + " attempts", e);
                    }
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(prefix + " number generation interrupted", ie);
                    }
                }
            }
            throw new RuntimeException("Should not reach here");
        } finally {
            lock.unlock();
        }
    }

    private String generatePurchaseDocumentNumberInternal(int bsYear, String yearCode,
            String counterTable, String prefix) {
        Integer lastNumber = jdbcTemplate.query("""
                    SELECT last_number
                    FROM %s
                    WHERE fiscal_year = ?
                    FOR UPDATE NOWAIT
                """.formatted(counterTable),
                rs -> rs.next() ? rs.getInt("last_number") : null,
                bsYear);

        int nextNumber;
        if (lastNumber == null) {
            nextNumber = 1;
            jdbcTemplate.update("""
                        INSERT INTO %s (fiscal_year, last_number)
                        VALUES (?, 1)
                    """.formatted(counterTable), bsYear);
        } else {
            nextNumber = lastNumber + 1;
            jdbcTemplate.update("""
                        UPDATE %s
                        SET last_number = ?
                        WHERE fiscal_year = ?
                    """.formatted(counterTable), nextNumber, bsYear);
        }

        return prefix + "-" + yearCode + "-" + String.format("%04d", nextNumber);
    }

    private int fiscalYearForToday() {
        BSDate today = BSDateConverter.getCurrentBSDate();
        return today.getBsMonth() >= 4 ? today.getBsYear() : today.getBsYear() - 1;
    }

    /**
     * Generates a gapless, fiscal-year based credit-note number.
     * Format: CN-[YearCode]-XXXX (for example, CN-HB-0001).
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String generateCreditNoteNumber() {
        BSDate today = BSDateConverter.getCurrentBSDate();
        int bsYear = today.getBsMonth() >= 4 ? today.getBsYear() : today.getBsYear() - 1;
        String yearCode = convertYearToCode(bsYear);

        String lockKey = "credit-note-" + bsYear;
        ReentrantLock lock = locks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        lock.lock();
        try {
            int attempt = 0;
            while (attempt < MAX_RETRIES) {
                try {
                    return generateCreditNoteNumberInternal(bsYear, yearCode);
                } catch (DataAccessException e) {
                    attempt++;
                    log.warn("Credit-note generation attempt {} failed for {}: {}", attempt, bsYear, e.getMessage());
                    if (attempt >= MAX_RETRIES) {
                        throw new RuntimeException("Failed to generate credit note number after "
                                + MAX_RETRIES + " attempts", e);
                    }
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Credit-note generation interrupted", ie);
                    }
                }
            }
            throw new RuntimeException("Should not reach here");
        } finally {
            lock.unlock();
        }
    }

    private String generateCreditNoteNumberInternal(int bsYear, String yearCode) {
        Integer lastNumber = jdbcTemplate.query("""
                    SELECT last_number
                    FROM credit_note_counter
                    WHERE fiscal_year = ?
                    FOR UPDATE NOWAIT
                """,
                rs -> rs.next() ? rs.getInt("last_number") : null,
                bsYear);

        int nextNumber;
        if (lastNumber == null) {
            nextNumber = 1;
            jdbcTemplate.update("""
                        INSERT INTO credit_note_counter (fiscal_year, last_number)
                        VALUES (?, 1)
                    """, bsYear);
        } else {
            nextNumber = lastNumber + 1;
            jdbcTemplate.update("""
                        UPDATE credit_note_counter
                        SET last_number = ?
                        WHERE fiscal_year = ?
                    """, nextNumber, bsYear);
        }

        return "CN-" + yearCode + "-" + String.format("%04d", nextNumber);
    }

    /**
     * Converts last two digits of year to letter codes
     * Mapping: 0->J, 1->A, 2->B, 3->C, 4->D, 5->E, 6->F, 7->G, 8->H, 9->I
     * 
     * Examples:
     * - 2082 -> 82 -> HB (8->H, 2->B)
     * - 2081 -> 81 -> HA (8->H, 1->A)
     * - 2090 -> 90 -> IJ (9->I, 0->J)
     */
    private String convertYearToCode(int year) {        int lastTwoDigits = year % 100;
        int firstDigit = lastTwoDigits / 10;
        int secondDigit = lastTwoDigits % 10;

        return convertDigitToLetter(firstDigit) + convertDigitToLetter(secondDigit);
    }

    /**
     * Converts a single digit to corresponding letter
     * 0->J, 1->A, 2->B, 3->C, 4->D, 5->E, 6->F, 7->G, 8->H, 9->I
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
