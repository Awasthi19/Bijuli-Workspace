package com.psi.Bijuli_Workspace.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.repository.RateRepository;

/**
 * Service class for managing Rate entities.
 */
@Service
public class RateService {

    private final RateRepository rateRepository;

    /**
     * Constructor for dependency injection.
     * @param rateRepository The repository to be injected.
     */
    @Autowired
    public RateService(RateRepository rateRepository) {
        this.rateRepository = rateRepository;
    }

    /**
     * Adds a new rate to the database.
     * @param rate The rate object to add.
     * @return The saved rate with its generated ID.
     */
    public Rate addRate(Rate rate) {
        return rateRepository.save(rate);
    }

    /**
     * Edits an existing rate identified by its ID.
     * @param id The ID of the rate to edit.
     * @param updatedRate The updated rate details.
     * @return The updated rate.
     * @throws RuntimeException if the rate is not found.
     */
    public Rate editRate(Long id, Rate updatedRate) {
        Rate existingRate = rateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rate not found"));
        existingRate.setRateType(updatedRate.getRateType());
        existingRate.setValue(updatedRate.getValue());
        existingRate.setMinThreshold(updatedRate.getMinThreshold());
        existingRate.setMaxThreshold(updatedRate.getMaxThreshold());
        existingRate.setCustomerType(updatedRate.getCustomerType());
        return rateRepository.save(existingRate);
    }

    /**
     * Retrieves all rates.
     * @return A list of all rates.
     */
    public List<Rate> getAllRates() {
        return rateRepository.findAll();
    }

    /**
     * Retrieves rates by rate type.
     * @param rateType The type of rate to retrieve.
     * @return A list of rates matching the rate type.
     */
    public List<Rate> getRatesByRateType(RateType rateType) {
        return rateRepository.findByRateType(rateType);
    }

    /**
     * Retrieves unit consumption rates for a specific customer type, ordered by minThreshold.
     * @param customerType The customer type (e.g., "GENERAL", "AGRICULTURE").
     * @return A list of unit consumption rates.
     */
    public List<Rate> getUnitConsumptionRates(String customerType) {
        return rateRepository.findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType.UNIT_CONSUMPTION, customerType);
    }

    /**
     * Retrieves penalty rates, ordered by minThreshold.
     * @return A list of penalty rates.
     */
    public List<Rate> getPenaltyRates() {
        return rateRepository.findByRateTypeOrderByMinThresholdAsc(RateType.PENALTY);
    }

    /**
     * Retrieves the customer registration rate for a specific customer type.
     * @param customerType The customer type.
     * @return The registration rate, or null if not found.
     */
    public Rate getCustomerRegistrationRate(String customerType) {
        List<Rate> rates = rateRepository.findByRateTypeAndCustomerType(RateType.CUSTOMER_REGISTRATION, customerType);
        return rates.isEmpty() ? null : rates.get(0);
    }

    /**
     * Retrieves the meter connection rate.
     * @return The meter connection rate, or null if not found.
     */
    public Rate getMeterConnectionRate() {
        List<Rate> rates = rateRepository.findByRateType(RateType.METER_CONNECTION);
        return rates.isEmpty() ? null : rates.get(0);
    }
}
