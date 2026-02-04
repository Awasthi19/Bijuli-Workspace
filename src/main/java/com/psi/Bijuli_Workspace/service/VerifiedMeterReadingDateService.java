package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.model.VerifiedMeterReadingDate;
import com.psi.Bijuli_Workspace.repository.VerifiedMeterReadingDateRepository;
import org.springframework.stereotype.Service;

@Service
public class VerifiedMeterReadingDateService {

    private final VerifiedMeterReadingDateRepository repository;

    public VerifiedMeterReadingDateService(
            VerifiedMeterReadingDateRepository repository) {
        this.repository = repository;
    }

    public VerifiedMeterReadingDate get() {
        return repository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Verified meter reading date is not configured"));
    }

    public VerifiedMeterReadingDate create(VerifiedMeterReadingDate request) {

        if (repository.existsBy()) {
            throw new RuntimeException(
                    "Verified meter reading date already exists");
        }

        return repository.save(request);
    }

    public VerifiedMeterReadingDate update(VerifiedMeterReadingDate request) {

        VerifiedMeterReadingDate existing = get();

        existing.setNextMonth(request.getNextMonth());
        existing.setDay(request.getDay());

        return repository.save(existing);
    }
}
