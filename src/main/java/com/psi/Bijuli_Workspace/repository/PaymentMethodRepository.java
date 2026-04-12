package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import com.psi.Bijuli_Workspace.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    Optional<PaymentMethod> findByIsCounterDefaultTrue();

    Optional<PaymentMethod> findByIsOnlineDefaultTrue();

    // Reset all counter defaults to false before setting a new one
    @Modifying
    @Query("UPDATE PaymentMethod p SET p.isCounterDefault = false WHERE p.isCounterDefault = true")
    void clearAllCounterDefaults();

    // Reset all online defaults to false before setting a new one
    @Modifying
    @Query("UPDATE PaymentMethod p SET p.isOnlineDefault = false WHERE p.isOnlineDefault = true")
    void clearAllOnlineDefaults();

    List<PaymentMethod> findByIsAvailableAtCounterTrue();
}