package com.psi.Bijuli_Workspace.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.PaymentMethod;
import com.psi.Bijuli_Workspace.repository.PaymentMethodRepository;

@Service
public class PaymentMethodService {

    @Autowired
    private PaymentMethodRepository repo;

    @Transactional
    public PaymentMethod save(PaymentMethod paymentMethod) {
        if (paymentMethod.getPrefix() != null) {
            paymentMethod.setPrefix(Character.toUpperCase(paymentMethod.getPrefix()));
        }

        // Guard: cannot be counter default if not available at counter
        if (paymentMethod.getIsCounterDefault() && !paymentMethod.getIsAvailableAtCounter()) {
            throw new IllegalArgumentException(
                    "A payment method must be available at counter before being set as counter default.");
        }

        if (paymentMethod.getIsCounterDefault()) {
            repo.clearAllCounterDefaults();
        }

        if (paymentMethod.getIsOnlineDefault()) {
            repo.clearAllOnlineDefaults();
        }

        return repo.save(paymentMethod);
    }

    // GET all — marks which ones are defaults (already flagged via booleans)
    public List<PaymentMethod> getAll() {
        return repo.findAll();
    }

    // GET all payment methods available at counter
    public List<PaymentMethod> getCounterAvailable() {
        return repo.findByIsAvailableAtCounterTrue();
    }

    // GET the single online default
    public Optional<PaymentMethod> getOnlineDefault() {
        return repo.findByIsOnlineDefaultTrue()
                .stream()
                .findFirst();
    }

    // GET the single counter default
    public Optional<PaymentMethod> getCounterDefault() {
        return repo.findByIsCounterDefaultTrue()
                .stream()
                .findFirst();
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Payment method not found with id: " + id);
        }
        repo.deleteById(id);
    }
}