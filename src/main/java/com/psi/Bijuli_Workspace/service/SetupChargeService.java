package com.psi.Bijuli_Workspace.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.SetupChargeDTO;
import com.psi.Bijuli_Workspace.model.SetupCharge;
import com.psi.Bijuli_Workspace.model.SetupSubcharge;
import com.psi.Bijuli_Workspace.repository.SetupChargeRepository;

@Service
public class SetupChargeService {
    
    private final SetupChargeRepository setupChargeRepository;
    
    public SetupChargeService(SetupChargeRepository setupChargeRepository) {
        this.setupChargeRepository = setupChargeRepository;
    }
    
    public List<SetupChargeDTO> getRegistrationSetupCharge(Long customerTypeId, Long ampereRatingId) {
        Optional<SetupCharge> setupChargeOpt = setupChargeRepository.findByName("CustomerRegistration");
        
        if (setupChargeOpt.isPresent()) {
            SetupCharge setupCharge = setupChargeOpt.get();
            List<SetupSubcharge> subCharges = setupCharge.getCharges();
            List<SetupChargeDTO> chargeDTOs = new ArrayList<>();
            
            for (SetupSubcharge subCharge : subCharges) {
                // Check if subcharge matches both customer type and ampere rating
                if ((customerTypeId == null || (subCharge.getCustomerType() != null && 
                    subCharge.getCustomerType().getId().equals(customerTypeId))) &&
                    (ampereRatingId == null || (subCharge.getAmpereRating() != null && 
                    subCharge.getAmpereRating().getId().equals(ampereRatingId)))) {
                    
                    SetupChargeDTO dto = new SetupChargeDTO();
                    dto.setId(subCharge.getId());
                    dto.setName(subCharge.getName());
                    dto.setAmount(subCharge.getAmount().doubleValue());
                    // Optionally add customerTypeId and ampereRatingId to DTO if needed
                    chargeDTOs.add(dto);
                }
            }
            
            return chargeDTOs;
        }
        
        return new ArrayList<>(); // Return empty list if no matching charges found
    }
}