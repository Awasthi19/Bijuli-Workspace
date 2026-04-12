package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment_methods")
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1)
    private Character prefix; // Single uppercase label e.g. 'C', 'O'

    @Column(name = "is_counter_default", nullable = false)
    private boolean isCounterDefault = false;

    @Column(name = "is_online_default", nullable = false)
    private boolean isOnlineDefault = false;

    @Column(name = "is_available_at_counter", nullable = false)
    private boolean isAvailableAtCounter;

    // ─── Constructors ───────────────────────────────────────────────

    public PaymentMethod() {
    }

    public PaymentMethod(String name, Character prefix, boolean isCounterDefault,
            boolean isOnlineDefault, boolean isAvailableAtCounter) {
        this.name = name;
        this.prefix = Character.toUpperCase(prefix);
        this.isCounterDefault = isCounterDefault;
        this.isOnlineDefault = isOnlineDefault;
        this.isAvailableAtCounter = isAvailableAtCounter;
    }

    // ─── Getters & Setters ──────────────────────────────────────────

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

    public Character getPrefix() {
        return prefix;
    }

    public void setPrefix(Character prefix) {
        this.prefix = Character.toUpperCase(prefix);
    }

    public void setCounterDefault(boolean counterDefault) {
        isCounterDefault = counterDefault;
    }

    public boolean getIsCounterDefault() {
        return isCounterDefault;
    }

    public void setOnlineDefault(boolean onlineDefault) {
        isOnlineDefault = onlineDefault;
    }

    public boolean getIsOnlineDefault() {
        return isOnlineDefault;
    }

    public boolean getIsAvailableAtCounter() {
        return isAvailableAtCounter;
    }

    public void setAvailableAtCounter(boolean availableAtCounter) {
        isAvailableAtCounter = availableAtCounter;
    }

    // ─── toString ───────────────────────────────────────────────────

    @Override
    public String toString() {
        return "PaymentMethod{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", prefix=" + prefix +
                ", isCounterDefault=" + isCounterDefault +
                ", isOnlineDefault=" + isOnlineDefault +
                ", isAvailableAtCounter=" + isAvailableAtCounter +
                '}';
    }
}