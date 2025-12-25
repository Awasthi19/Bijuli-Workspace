package com.psi.Bijuli_Workspace.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "receipt_counter")
@IdClass(ReceiptCounter.ReceiptCounterId.class)
public class ReceiptCounter {

    @Id
    @Column(name = "fiscal_year", nullable = false)
    private int fiscalYear;

    @Id
    @Column(name = "payment_prefix", nullable = false, length = 1)
    private String paymentPrefix;

    @Column(name = "last_number", nullable = false)
    private int lastNumber;

    protected ReceiptCounter() {
        // JPA
    }

    public ReceiptCounter(int fiscalYear, String paymentPrefix) {
        this.fiscalYear = fiscalYear;
        this.paymentPrefix = paymentPrefix;
        this.lastNumber = 0;
    }

    public int getFiscalYear() {
        return fiscalYear;
    }

    public String getPaymentPrefix() {
        return paymentPrefix;
    }

    public int getLastNumber() {
        return lastNumber;
    }

    public void increment() {
        this.lastNumber++;
    }

    /**
     * Composite key for ReceiptCounter
     */
    static class ReceiptCounterId implements Serializable {

        private int fiscalYear;
        private String paymentPrefix;

        public ReceiptCounterId() {}

        public ReceiptCounterId(int fiscalYear, String paymentPrefix) {
            this.fiscalYear = fiscalYear;
            this.paymentPrefix = paymentPrefix;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ReceiptCounterId)) return false;
            ReceiptCounterId that = (ReceiptCounterId) o;
            return fiscalYear == that.fiscalYear &&
                   Objects.equals(paymentPrefix, that.paymentPrefix);
        }

        @Override
        public int hashCode() {
            return Objects.hash(fiscalYear, paymentPrefix);
        }
    }
}
