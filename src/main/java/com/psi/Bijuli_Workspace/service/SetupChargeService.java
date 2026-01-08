package com.psi.Bijuli_Workspace.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.Comparator;

import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.SetupChargeDTO;
import com.psi.Bijuli_Workspace.model.SetupCharge;
import com.psi.Bijuli_Workspace.model.SetupSubcharge;
import com.psi.Bijuli_Workspace.repository.SetupChargeRepository;

import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
public class SetupChargeService {

    private final SetupChargeRepository setupChargeRepository;

    public SetupChargeService(SetupChargeRepository setupChargeRepository) {
        this.setupChargeRepository = setupChargeRepository;
    }

    public List<SetupChargeDTO> getRegistrationSetupCharge() {
        Optional<SetupCharge> setupChargeOpt = setupChargeRepository.findByName("CustomerRegistration");

        if (setupChargeOpt.isPresent()) {
            SetupCharge setupCharge = setupChargeOpt.get();
            List<SetupSubcharge> subCharges = setupCharge.getCharges();
            // Sort the subcharges by ID
            List<SetupSubcharge> sortedSubCharges = subCharges.stream()
                    .sorted(Comparator.comparing(SetupSubcharge::getId))
                    .collect(Collectors.toList());
            List<SetupChargeDTO> chargeDTOs = new ArrayList<>();

            for (SetupSubcharge subCharge : subCharges) {
                SetupChargeDTO dto = new SetupChargeDTO();
                dto.setId(subCharge.getId());
                dto.setName(subCharge.getName());
                dto.setAmount(subCharge.getAmount().doubleValue());
                chargeDTOs.add(dto);
            }

            return chargeDTOs;
        }

        return new ArrayList<>(); // Return empty list if no matching charges found
    }

    public List<SetupChargeDTO> getMeterChangeSetupCharge() {
        Optional<SetupCharge> setupChargeOpt = setupChargeRepository.findByName("MeterChange");
    
        if (setupChargeOpt.isPresent()) {
            SetupCharge setupCharge = setupChargeOpt.get();
            List<SetupSubcharge> subCharges = setupCharge.getCharges();
            List<SetupChargeDTO> chargeDTOs = new ArrayList<>();
    
            for (SetupSubcharge subCharge : subCharges) {
                SetupChargeDTO dto = new SetupChargeDTO();
                dto.setId(subCharge.getId());
                dto.setName(subCharge.getName());
                dto.setAmount(subCharge.getAmount().doubleValue());
                chargeDTOs.add(dto);
            }
    
            return chargeDTOs;
        }
    
        return new ArrayList<>();
    }

    public List<SetupChargeDTO> getEditPageCharge() {
        Optional<SetupCharge> namsariChargeOpt = setupChargeRepository.findByName("MeterNamsari");
    
        if (namsariChargeOpt.isEmpty()) {
            return Collections.emptyList();
        }
    
        SetupCharge setupCharge = namsariChargeOpt.get();
        return setupCharge.getCharges().stream()
                .map(subCharge -> {
                    SetupChargeDTO dto = new SetupChargeDTO();
                    dto.setId(subCharge.getId());
                    dto.setName(subCharge.getName());
                    dto.setAmount(subCharge.getAmount().doubleValue());
                    return dto;
                })
                .collect(Collectors.toList());
    }

}