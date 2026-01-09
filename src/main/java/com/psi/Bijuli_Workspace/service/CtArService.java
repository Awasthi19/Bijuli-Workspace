package com.psi.Bijuli_Workspace.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.TransformerDTO;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.Transformer;
import com.psi.Bijuli_Workspace.repository.AmpereRatingRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.TransformerRepository;

@Service
public class CtArService {

    @Autowired
    private CustomerTypeRepository customerTypeRepository;

    @Autowired
    private AmpereRatingRepository ampereRatingRepository;

    @Autowired
    private TransformerRepository transformerRepository;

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

    public List<TransformerDTO> getAllTransformers() {
        return transformerRepository.findAll()
                .stream()
                .map(this::convertToTransformerDTO)
                .collect(Collectors.toList());
    }

    // Conversion methods
    private CustomerTypeDTO convertToCustomerTypeDTO(CustomerType customerType) {
        return new CustomerTypeDTO(
                customerType.getId(),
                customerType.getCustomerTypeName());
    }

    private AmpereRatingDTO convertToAmpereRatingDTO(AmpereRating ampereRating) {
        return new AmpereRatingDTO(
                ampereRating.getId(),
                ampereRating.getAmpereRating());
    }

    private TransformerDTO convertToTransformerDTO(Transformer transformer) {
        return new TransformerDTO(
                transformer.getId(),
                transformer.getTransformerName());
    }
}
