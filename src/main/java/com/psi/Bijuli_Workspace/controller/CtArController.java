package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.TransformerDTO;
import com.psi.Bijuli_Workspace.service.CtArService;

@RestController
@RequestMapping("/api/")
public class CtArController {

    @Autowired
    private CtArService ctArService;

    @GetMapping("/ctar")
    public ResponseEntity<Map<String, List<?>>> getAllCustomerTypesAndAmpereRatings() {
        Map<String, List<?>> response = new HashMap<>();
        
        List<CustomerTypeDTO> customerTypes = ctArService.getAllCustomerTypes();
        List<AmpereRatingDTO> ampereRatings = ctArService.getAllAmpereRatings();
        List<TransformerDTO> transformers = ctArService.getAllTransformers();
        
        response.put("customerTypes", customerTypes);
        response.put("ampereRatings", ampereRatings);
        response.put("transformers", transformers);
        
        return ResponseEntity.ok(response);
    }
}
