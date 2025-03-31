package com.psi.Bijuli_Workspace.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.repository.AmpereRatingRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CtArService {

    @Autowired
    private CustomerTypeRepository customerTypeRepository;

    @Autowired
    private AmpereRatingRepository ampereRatingRepository;

    public List<CustomerTypeDTO> getAllCustomerTypes() {
        return customerTypeRepository.findAll()
            .stream()
            .map(this::convertToCustomerTypeDTO)
            .collect(Collectors.toList());
    }

    public List<AmpereRatingDTO> getAllAmpereRatings() {
        return ampereRatingRepository.findAll()
            .stream()
            .map(this::convertToAmpereRatingDTO)
            .collect(Collectors.toList());
    }

    // Conversion methods
    private CustomerTypeDTO convertToCustomerTypeDTO(CustomerType customerType) {
        return new CustomerTypeDTO(
            customerType.getId(),
            customerType.getCustomerTypeName()
        );
    }

    private AmpereRatingDTO convertToAmpereRatingDTO(AmpereRating ampereRating) {
        return new AmpereRatingDTO(
            ampereRating.getId(),
            ampereRating.getAmpereRating()
        );
    }
}
