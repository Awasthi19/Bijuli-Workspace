package com.psi.Bijuli_Workspace.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.recurringrates.CreateRecurringRateRequest;
import com.psi.Bijuli_Workspace.dto.recurringrates.CreateSlabRequest;
import com.psi.Bijuli_Workspace.dto.recurringrates.RecurringRateDTO;
import com.psi.Bijuli_Workspace.dto.recurringrates.RecurringRateSlabDTO;
import com.psi.Bijuli_Workspace.dto.recurringrates.UpdateRecurringRateRequest;
import com.psi.Bijuli_Workspace.dto.recurringrates.UpdateSlabRequest;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.RecurringRateSlab;
import com.psi.Bijuli_Workspace.model.RecurringRates;
import com.psi.Bijuli_Workspace.repository.AmpereRatingRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.RecurringRateSlabRepository;
import com.psi.Bijuli_Workspace.repository.RecurringRatesRepository;

@Service
public class RecurringRatesService {

    @Autowired
    private RecurringRatesRepository recurringRatesRepository;

    @Autowired
    private RecurringRateSlabRepository slabRepository;

    @Autowired
    private AmpereRatingRepository ampereRatingRepository;

    @Autowired
    private CustomerTypeRepository customerTypeRepository;

    // List all recurring rates without slabs
    public List<RecurringRateDTO> getAllRecurringRates() {
        return recurringRatesRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get single recurring rate with slabs
    public RecurringRateDTO getRecurringRateById(Long id) {
        RecurringRates recurringRate = recurringRatesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring rate not found with id: " + id));
        return convertToDTOWithSlabs(recurringRate);
    }

    // Create recurring rate
    @Transactional
    public RecurringRateDTO createRecurringRate(CreateRecurringRateRequest request) {
        RecurringRates recurringRate = new RecurringRates();
        recurringRate.setDescription(request.getDescription());
        recurringRate.setBaseAmount(request.getBaseAmount());
        recurringRate.setActive(request.getActive());
        recurringRate.setPenaltyApplicable(request.getPenaltyApplicable());
        recurringRate.setIntervalInMonths(request.getIntervalInMonths());
        recurringRate.setBsExecutionDay(request.getBsExecutionDay());
        recurringRate.setCreatedDate(LocalDateTime.now());

        RecurringRates saved = recurringRatesRepository.save(recurringRate);
        return convertToDTO(saved);
    }

    // Update recurring rate
    @Transactional
    public RecurringRateDTO updateRecurringRate(Long id, UpdateRecurringRateRequest request) {
        RecurringRates recurringRate = recurringRatesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring rate not found with id: " + id));

        if (request.getDescription() != null) {
            recurringRate.setDescription(request.getDescription());
        }
        recurringRate.setBaseAmount(request.getBaseAmount());
        recurringRate.setIntervalInMonths(request.getIntervalInMonths());
        if (request.getActive() != null) {
            recurringRate.setActive(request.getActive());
        }
        if (request.getPenaltyApplicable() != null) {
            recurringRate.setPenaltyApplicable(request.getPenaltyApplicable());
        }
        recurringRate.setBsExecutionDay(request.getBsExecutionDay());
        recurringRate.setUpdatedDate(LocalDateTime.now());

        RecurringRates updated = recurringRatesRepository.save(recurringRate);
        return convertToDTO(updated);
    }

    // Delete recurring rate
    @Transactional
    public void deleteRecurringRate(Long id) {
        if (!recurringRatesRepository.existsById(id)) {
            throw new RuntimeException("Recurring rate not found with id: " + id);
        }
        recurringRatesRepository.deleteById(id);
    }

    // Add slab
    @Transactional
    public RecurringRateSlabDTO addSlab(CreateSlabRequest request) {
        RecurringRates recurringRate = recurringRatesRepository.findById(request.getRecurringRateId())
                .orElseThrow(() -> new RuntimeException("Recurring rate not found"));

        AmpereRating ampereRating = ampereRatingRepository.findById(request.getAmpereRatingId())
                .orElseThrow(() -> new RuntimeException("Ampere rating not found"));

        CustomerType customerType = customerTypeRepository.findById(request.getCustomerTypeId())
                .orElseThrow(() -> new RuntimeException("Customer type not found"));

        // Check if slab already exists
        slabRepository.findByRecurringRateAndAmpereRatingAndCustomerType(
                recurringRate, ampereRating, customerType)
                .ifPresent(s -> {
                    throw new RuntimeException("Slab already exists for this combination");
                });

        RecurringRateSlab slab = new RecurringRateSlab();
        slab.setRecurringRate(recurringRate);
        slab.setAmpereRating(ampereRating);
        slab.setCustomerType(customerType);
        slab.setAmount(request.getAmount());

        RecurringRateSlab saved = slabRepository.save(slab);
        return convertSlabToDTO(saved);
    }

    // Update slab
    @Transactional
    public RecurringRateSlabDTO updateSlab(Long slabId, UpdateSlabRequest request) {
        RecurringRateSlab slab = slabRepository.findById(slabId)
                .orElseThrow(() -> new RuntimeException("Slab not found with id: " + slabId));

        slab.setAmount(request.getAmount());
        RecurringRateSlab updated = slabRepository.save(slab);
        return convertSlabToDTO(updated);
    }

    // Delete slab
    @Transactional
    public void deleteSlab(Long slabId) {
        if (!slabRepository.existsById(slabId)) {
            throw new RuntimeException("Slab not found with id: " + slabId);
        }
        slabRepository.deleteById(slabId);
    }

    // Convert to DTO without slabs
    private RecurringRateDTO convertToDTO(RecurringRates recurringRate) {
        RecurringRateDTO dto = new RecurringRateDTO();
        dto.setId(recurringRate.getId());
        dto.setDescription(recurringRate.getDescription());
        dto.setBaseAmount(recurringRate.getBaseAmount());
        dto.setActive(recurringRate.isActive());
        dto.setPenaltyApplicable(recurringRate.isPenaltyApplicable());
        dto.setIntervalInMonths(recurringRate.getIntervalInMonths());
        dto.setBsExecutionDay(recurringRate.getBsExecutionDay());
        dto.setCreatedDate(recurringRate.getCreatedDate());
        dto.setUpdatedDate(recurringRate.getUpdatedDate());
        return dto;
    }

    private RecurringRateDTO convertToDTOWithSlabs(RecurringRates recurringRate) {

        RecurringRateDTO dto = convertToDTO(recurringRate);

        List<RecurringRateSlabDTO> slabs = slabRepository
                .findByRecurringRateId(recurringRate.getId())
                .stream()
                .map(this::convertSlabToDTO)
                .collect(Collectors.toList());

        dto.setSlabs(slabs);

        return dto;
    }

    // Convert slab to DTO
    private RecurringRateSlabDTO convertSlabToDTO(RecurringRateSlab slab) {
        RecurringRateSlabDTO dto = new RecurringRateSlabDTO();
        dto.setId(slab.getId());
        dto.setRecurringRateId(slab.getRecurringRate().getId());
        dto.setAmpereRatingId(slab.getAmpereRating().getId());
        dto.setAmpereRatingName(slab.getAmpereRating().getAmpereRating());
        dto.setCustomerTypeId(slab.getCustomerType().getId());
        dto.setCustomerTypeName(slab.getCustomerType().getCustomerTypeName());
        dto.setAmount(slab.getAmount());
        return dto;
    }
}
