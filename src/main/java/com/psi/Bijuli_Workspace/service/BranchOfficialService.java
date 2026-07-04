package com.psi.Bijuli_Workspace.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.dto.BranchOfficialResponse;
import com.psi.Bijuli_Workspace.model.BranchOfficial;
import com.psi.Bijuli_Workspace.repository.BranchOfficialRepository;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@Service
public class BranchOfficialService {

    @Autowired
    private BranchOfficialRepository branchOfficialRepository;

    @Autowired
    private TenantProperties tenantProperties;

    @Transactional(readOnly = true)
    public List<BranchOfficialResponse> getAllBranchOfficials() {
        List<BranchOfficial> allOfficials = new ArrayList<>();

        List<BranchOfficial> tenantOfficials = branchOfficialRepository.findAll();
        allOfficials.addAll(tenantOfficials);

        return allOfficials.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BranchOfficialResponse> getBranchOfficialsByTenant(String tenantId) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        List<BranchOfficial> officials = branchOfficialRepository.findAll();
        return officials.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BranchOfficialResponse getBranchOfficialById(String tenantId, Long id) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Optional<BranchOfficial> official = branchOfficialRepository.findById(id);
        if (!official.isPresent()) {
            throw new Exception("Branch official not found");
        }
        return convertToDTO(official.get());
    }

    @Transactional
    public BranchOfficialResponse createBranchOfficial(String tenantId, BranchOfficial branchOfficial,
            MultipartFile photoFile) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        // Validate required fields
        if (branchOfficial.getName() == null || branchOfficial.getTitle() == null) {
            throw new Exception("Name and title are required");
        }

        // Handle photo upload
        if (photoFile != null && !photoFile.isEmpty()) {
            String photoPath = uploadFile(photoFile, branchOfficial.getName());
            branchOfficial.setPhoto(photoPath);
        }

        // Save branch official
        BranchOfficial savedOfficial = branchOfficialRepository.save(branchOfficial);
        ActivityLogger.log(tenantId, null, "Branch Official Created: " + branchOfficial.getName(), "");

        return convertToDTO(savedOfficial);
    }

    @Transactional
    public BranchOfficialResponse updateBranchOfficial(String tenantId, Long id, BranchOfficial officialDetails,
            MultipartFile photoFile) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Optional<BranchOfficial> officialOptional = branchOfficialRepository.findById(id);
        if (!officialOptional.isPresent()) {
            throw new Exception("Branch official not found");
        }

        BranchOfficial official = officialOptional.get();

        // Update fields if provided
        if (officialDetails.getName() != null) {
            official.setName(officialDetails.getName());
        }

        if (officialDetails.getTitle() != null) {
            official.setTitle(officialDetails.getTitle());
        }

        if (officialDetails.getMobile() != null) {
            official.setMobile(officialDetails.getMobile());
        }

        // Handle photo upload
        if (photoFile != null && !photoFile.isEmpty()) {
            String photoPath = uploadFile(photoFile, official.getName());
            official.setPhoto(photoPath);
        }

        // Save updated branch official
        BranchOfficial updatedOfficial = branchOfficialRepository.save(official);
        ActivityLogger.log(tenantId, null, "Branch Official Updated: " + official.getName(), "");

        return convertToDTO(updatedOfficial);
    }

    @Transactional
    public void deleteBranchOfficial(String tenantId, Long id) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Optional<BranchOfficial> official = branchOfficialRepository.findById(id);
        if (!official.isPresent()) {
            throw new Exception("Branch official not found");
        }

        branchOfficialRepository.delete(official.get());
        ActivityLogger.log(tenantId, null, "Branch Official Deleted: " + official.get().getName(), "");
    }

    private String uploadFile(MultipartFile file, String officialName) throws Exception {
        // Validate file type (JPEG, PNG, SVG)
        String contentType = file.getContentType();
        if (!List.of("image/jpeg", "image/png", "image/svg+xml").contains(contentType)) {
            throw new Exception("Only JPEG, PNG, or SVG images are allowed");
        }

        // Create directory if it doesn't exist
        Path uploadPath = Paths.get("uploads");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        // Determine file extension based on content type
        String extension;
        if (contentType.equals("image/jpeg")) {
            extension = ".jpeg";
        } else if (contentType.equals("image/png")) {
            extension = ".png";
        } else if (contentType.equals("image/svg+xml")) {
            extension = ".svg";
        } else {
            throw new Exception("Unsupported image type");
        }

        // Generate file name with official name
        String fileName = "official_" + officialName + extension;
        Path filePath = uploadPath.resolve(fileName);

        // Save file
        Files.copy(file.getInputStream(), filePath);
        return "uploads/" + fileName;
    }

    private BranchOfficialResponse convertToDTO(BranchOfficial official) {
        BranchOfficialResponse dto = new BranchOfficialResponse();
        dto.setId(official.getId());
        dto.setName(official.getName());
        dto.setTitle(official.getTitle());
        dto.setPhoto(official.getPhoto());
        dto.setMobile(official.getMobile());
        return dto;
    }
}