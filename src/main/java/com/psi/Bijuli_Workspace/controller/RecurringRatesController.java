package com.psi.Bijuli_Workspace.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.recurringrates.CreateRecurringRateRequest;
import com.psi.Bijuli_Workspace.dto.recurringrates.CreateSlabRequest;
import com.psi.Bijuli_Workspace.dto.recurringrates.RecurringRateDTO;
import com.psi.Bijuli_Workspace.dto.recurringrates.RecurringRateSlabDTO;
import com.psi.Bijuli_Workspace.dto.recurringrates.UpdateRecurringRateRequest;
import com.psi.Bijuli_Workspace.dto.recurringrates.UpdateSlabRequest;
import com.psi.Bijuli_Workspace.service.RecurringRatesService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class RecurringRatesController {

    @Autowired
    private RecurringRatesService recurringRatesService;

    /**
     * GET /api/recurring-rates - List all recurring rates (without slabs)
     */
    @GetMapping("/recurring-rates")
    public ResponseEntity<List<RecurringRateDTO>> getAllRecurringRates() {
        List<RecurringRateDTO> rates = recurringRatesService.getAllRecurringRates();
        return ResponseEntity.ok(rates);
    }

    /**
     * GET /api/recurring-rates/{id} - Get single recurring rate with slabs
     */
    @GetMapping("/recurring-rates/{id}")
    public ResponseEntity<RecurringRateDTO> getRecurringRateById(@PathVariable Long id) {
        RecurringRateDTO rate = recurringRatesService.getRecurringRateById(id);
        return ResponseEntity.ok(rate);
    }

    /**
     * POST /api/recurring-rate - Create new recurring rate
     */
    @PostMapping("/recurring-rate")
    public ResponseEntity<RecurringRateDTO> createRecurringRate(
            @Valid @RequestBody CreateRecurringRateRequest request) {
        RecurringRateDTO created = recurringRatesService.createRecurringRate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/recurring-rate/{id} - Update recurring rate
     */
    @PutMapping("/recurring-rate/{id}")
    public ResponseEntity<RecurringRateDTO> updateRecurringRate(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRecurringRateRequest request) {
        RecurringRateDTO updated = recurringRatesService.updateRecurringRate(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/recurring-rate/{id} - Delete recurring rate
     */
    @DeleteMapping("/recurring-rate/{id}")
    public ResponseEntity<Void> deleteRecurringRate(@PathVariable Long id) {
        recurringRatesService.deleteRecurringRate(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/recurring-rates/slab - Add new slab
     */
    @PostMapping("/recurring-rates/slab")
    public ResponseEntity<RecurringRateSlabDTO> addSlab(
            @Valid @RequestBody CreateSlabRequest request) {
        RecurringRateSlabDTO created = recurringRatesService.addSlab(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/recurring-rates/slab/{id} - Update slab
     */
    @PutMapping("/recurring-rates/slab/{id}")
    public ResponseEntity<RecurringRateSlabDTO> updateSlab(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSlabRequest request) {
        RecurringRateSlabDTO updated = recurringRatesService.updateSlab(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/recurring-rates/slab/{id} - Delete slab
     */
    @DeleteMapping("/recurring-rates/slab/{id}")
    public ResponseEntity<Void> deleteSlab(@PathVariable Long id) {
        recurringRatesService.deleteSlab(id);
        return ResponseEntity.noContent().build();
    }
}
