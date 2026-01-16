package com.psi.Bijuli_Workspace.accounting.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.CreateFinancialYearRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.FinancialYearResponse;
import com.psi.Bijuli_Workspace.accounting.dto.report.FinancialYearUpdateRequest;
import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class FinancialYearService {

    private final FinancialYearRepository repository;

    public FinancialYearService(FinancialYearRepository repository) {
        this.repository = repository;
    }

    // =========================
    // CREATE
    // =========================

    @Transactional
    public FinancialYear createYear(CreateFinancialYearRequest request) {

        // 1️⃣ Prevent duplicate BS year
        if (repository.existsByBsYear(request.getBsYear())) {
            throw new IllegalArgumentException(
                    "Financial year already exists for BS year " + request.getBsYear());
        }

        // 2️⃣ Build entity
        FinancialYear year = new FinancialYear();
        year.setBsYear(request.getBsYear());

        // 3️⃣ Convert BS → AD (single source of truth)
        year.setStartDateAd(
                BSDateConverter.convertBSToADString(request.getStartDateBs()));

        year.setEndDateAd(
                BSDateConverter.convertBSToADString(request.getEndDateBs()));

        // 4️⃣ Default state
        year.setStatus(FinancialYearStatus.CLOSED);

        // 5️⃣ Save
        return repository.save(year);
    }

    // =========================
    // OPEN / CLOSE
    // =========================

    @Transactional
    public void openYear(Long id) {

        if (repository.existsByStatus(FinancialYearStatus.OPEN)) {
            throw new IllegalStateException(
                    "Another financial year is already open");
        }

        FinancialYear year = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial year not found"));

        if (year.getStatus() == FinancialYearStatus.OPEN) {
            return; // already open, do nothing
        }

        year.setStatus(FinancialYearStatus.OPEN);
        repository.save(year);
    }

    @Transactional
    public void closeYear(Long id) {

        FinancialYear year = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial year not found"));

        if (year.getStatus() != FinancialYearStatus.OPEN) {
            throw new IllegalStateException(
                    "Only an OPEN year can be closed");
        }

        year.setStatus(FinancialYearStatus.CLOSED);
        repository.save(year);
    }

    // =========================
    // READ
    // =========================

    public List<FinancialYearResponse> getAll() {
        return repository.findAll().stream()
                .map(year -> new FinancialYearResponse(
                        year.getId(),
                        year.getBsYear(),
                        year.getFiscalYearLabel(),
                        BSDateConverter.convertADToBSString(year.getStartDateAd()),
                        BSDateConverter.convertADToBSString(year.getEndDateAd()),
                        year.getStartDateAd(),
                        year.getEndDateAd(),
                        year.getStatus()))
                .toList();
    }

    public FinancialYear getOpenYear() {
        return repository.findByStatus(FinancialYearStatus.OPEN)
                .orElseThrow(() -> new RuntimeException("No open financial year found"));
    }

    // =========================
    // UPDATE
    // =========================
    @Transactional
    public FinancialYear updateYear(
            Long id,
            FinancialYearUpdateRequest request) {

        FinancialYear year = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial year not found"));

        if (year.getStatus() == FinancialYearStatus.CLOSED) {
            throw new IllegalStateException(
                    "Closed financial years cannot be modified");
        }

        // Prevent duplicate BS year (excluding current record)
        if (repository.existsByBsYear(request.getBsYear())
                && !year.getBsYear().equals(request.getBsYear())) {
            throw new IllegalArgumentException(
                    "Financial year already exists for BS year " + request.getBsYear());
        }

        // Convert BS → AD (single source of truth)
        var startDateAd = BSDateConverter.convertBSToADString(request.getStartDateBs());
        var endDateAd = BSDateConverter.convertBSToADString(request.getEndDateBs());

        // Validate AD dates
        if (!startDateAd.isBefore(endDateAd)) {
            throw new IllegalArgumentException(
                    "Start date must be before end date");
        }

        // Update entity
        year.setBsYear(request.getBsYear());
        year.setStartDateAd(startDateAd);
        year.setEndDateAd(endDateAd);

        return repository.save(year);
    }
}
