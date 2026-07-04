package com.psi.Bijuli_Workspace.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.CounterSettingResponse;
import com.psi.Bijuli_Workspace.model.PaymentMethod;
import com.psi.Bijuli_Workspace.service.BranchService;
import com.psi.Bijuli_Workspace.service.PaymentMethodService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    @Autowired
    private PaymentMethodService service;

    @Autowired
    private BranchService branchService;

    // POST - Create new payment method
    @PostMapping
    public ResponseEntity<PaymentMethod> create(@RequestBody PaymentMethod paymentMethod) {
        PaymentMethod saved = service.save(paymentMethod);
        return ResponseEntity.status(201).body(saved);
    }

    // GET all - defaults are flagged via isCounterDefault / isOnlineDefault
    // booleans
    @GetMapping
    public ResponseEntity<List<PaymentMethod>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // GET counter settings: payment methods available at counter + office receipt copy flag
    @GetMapping("/counter-setting")
    public ResponseEntity<?> getCounterSetting() {
        try {
            List<PaymentMethod> paymentMethods = service.getCounterAvailable();
            Boolean hasOfficeReceiptCopy = branchService.getHasOfficeReceiptCopy();
            return ResponseEntity.ok(new CounterSettingResponse(paymentMethods, hasOfficeReceiptCopy));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/online-default")
    public ResponseEntity<?> getOnlineDefault(@RequestParam String tenant) {

        try {
            TenantContext.setTenant(tenant);

            return service.getOnlineDefault()
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        } finally {
            TenantContext.clear();
        }
    }

    // GET single counter default payment method
    @GetMapping("/counter-default")
    public ResponseEntity<PaymentMethod> getCounterDefault() {
        return service.getCounterDefault()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE - Delete payment method by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}