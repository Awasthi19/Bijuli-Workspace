package com.psi.Bijuli_Workspace.accounting.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;

@Service
public class FinancialYearService {

    private final FinancialYearRepository repository;

    public FinancialYearService(FinancialYearRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public FinancialYear createYear(FinancialYear year) {

        if (repository.existsByStatus(FinancialYearStatus.OPEN)) {
            throw new RuntimeException("An open financial year already exists");
        }

        year.setStatus(FinancialYearStatus.OPEN);
        return repository.save(year);
    }

    public List<FinancialYear> getAll() {
        return repository.findAll();
    }

    public FinancialYear getOpenYear() {
        return repository.findByStatus(FinancialYearStatus.OPEN)
                .orElseThrow(() -> new RuntimeException("No open financial year found"));
    }

    @Transactional
    public void closeYear(Long id) {
        FinancialYear year = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial year not found"));

        year.setStatus(FinancialYearStatus.CLOSED);
        repository.save(year);
    }
}
