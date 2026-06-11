package com.psi.Bijuli_Workspace.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.dto.BranchResponse;
import com.psi.Bijuli_Workspace.dto.PosSettingsResponse;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@Service
public class BranchService {

    @Autowired
    private BranchRepository branchRepository;

    private final List<String> tenantIds = Arrays.asList("tenant1", "tenant2", "tenant3", "tenant4", "test");

    @Transactional(readOnly = true)
    public List<BranchResponse> getAllBranches() {
        List<Branch> allBranches = new ArrayList<>();

        List<Branch> tenantBranches = branchRepository.findAll();
        allBranches.addAll(tenantBranches);

        return allBranches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByTenant(String tenantId) throws Exception {
        if (!tenantIds.contains(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        List<Branch> branches = branchRepository.findAll();
        return branches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BranchResponse getBranchById(String tenantId, Long id) throws Exception {
        if (!tenantIds.contains(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Optional<Branch> branch = branchRepository.findById(id);
        if (!branch.isPresent()) {
            throw new Exception("Branch not found");
        }
        return convertToDTO(branch.get());
    }

    @Transactional
    public BranchResponse createBranch(
            String tenantId,
            Branch branch,
            MultipartFile photoFile,
            MultipartFile logoFile,
            MultipartFile titlePhotoFile) throws Exception {

        if (!tenantIds.contains(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        // Validate required fields
        if (branch.getName() == null || branch.getAddress() == null) {
            throw new Exception("Branch name and address are required");
        }

        // Check if branch name already exists in this tenant
        Optional<Branch> existingBranch = branchRepository.findByName(branch.getName());
        if (existingBranch.isPresent()) {
            throw new Exception("Branch with this name already exists in this tenant");
        }

        // Handle photo upload
        if (photoFile != null && !photoFile.isEmpty()) {
            String photoPath = uploadFile(photoFile, "photo", branch.getName());
            branch.setPhoto(photoPath);
        }

        // Handle logo upload
        if (logoFile != null && !logoFile.isEmpty()) {
            String logoPath = uploadFile(logoFile, "logo", branch.getName());
            branch.setLogo(logoPath);
        }

        // Handle title photo upload
        if (titlePhotoFile != null && !titlePhotoFile.isEmpty()) {
            String titlePhotoPath = uploadFile(titlePhotoFile, "titlephoto", branch.getName());
            branch.setTitlephoto(titlePhotoPath);
        }

        // Save branch
        Branch savedBranch = branchRepository.save(branch);
        ActivityLogger.log(tenantId, null, "Branch Created: " + branch.getName(), "");

        return convertToDTO(savedBranch);
    }

    @Transactional
    public BranchResponse updateBranch(
            String tenantId,
            Long id,
            Branch branchDetails,
            MultipartFile photoFile,
            MultipartFile logoFile,
            MultipartFile titlePhotoFile) throws Exception {

        if (!tenantIds.contains(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Optional<Branch> branchOptional = branchRepository.findById(id);
        if (!branchOptional.isPresent()) {
            throw new Exception("Branch not found in this tenant");
        }

        Branch branch = branchOptional.get();

        // Update fields if provided
        if (branchDetails.getName() != null) {
            branch.setName(branchDetails.getName());
        }

        if (branchDetails.getAddress() != null) {
            branch.setAddress(branchDetails.getAddress());
        }

        if (branchDetails.getEmail() != null) {
            branch.setEmail(branchDetails.getEmail());
        }

        if (branchDetails.getMobile() != null) {
            branch.setMobile(branchDetails.getMobile());
        }

        // Handle photo upload
        if (photoFile != null && !photoFile.isEmpty()) {
            String photoPath = uploadFile(photoFile, "photo", branch.getName());
            branch.setPhoto(photoPath);
        }

        // Handle logo upload
        if (logoFile != null && !logoFile.isEmpty()) {
            String logoPath = uploadFile(logoFile, "logo", branch.getName());
            branch.setLogo(logoPath);
        }

        // Handle title photo upload
        if (titlePhotoFile != null && !titlePhotoFile.isEmpty()) {
            String titlePhotoPath = uploadFile(titlePhotoFile, "titlephoto", branch.getName());
            branch.setTitlephoto(titlePhotoPath);
        }

        // Save updated branch
        Branch updatedBranch = branchRepository.save(branch);
        ActivityLogger.log(tenantId, null, "Branch Updated: " + branch.getName(), "");

        return convertToDTO(updatedBranch);
    }

    @Transactional
    public void deleteBranch(String tenantId, Long id) throws Exception {
        if (!tenantIds.contains(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Optional<Branch> branch = branchRepository.findById(id);
        if (!branch.isPresent()) {
            throw new Exception("Branch not found in this tenant");
        }

        branchRepository.delete(branch.get());
        ActivityLogger.log(tenantId, null, "Branch Deleted: " + branch.get().getName(), "");
    }

    private String uploadFile(MultipartFile file, String fileType, String branchName) throws Exception {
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

        // Generate file name with branch name and file type
        String fileName = branchName + "_" + fileType + extension;
        Path filePath = uploadPath.resolve(fileName);

        // Save file
        Files.copy(file.getInputStream(), filePath);
        return "uploads/" + fileName;
    }

    private BranchResponse convertToDTO(Branch branch) {
        BranchResponse dto = new BranchResponse();
        dto.setId(branch.getId());
        dto.setName(branch.getName());
        dto.setPhoto(branch.getPhoto());
        dto.setLogo(branch.getLogo());
        dto.setTitlephoto(branch.getTitlephoto());
        dto.setAddress(branch.getAddress());
        dto.setEmail(branch.getEmail());
        dto.setMobile(branch.getMobile());
        return dto;
    }

    private Branch getSingleBranch() throws Exception {
        Optional<Branch> branch = branchRepository.findTopByOrderByIdAsc();
        if (!branch.isPresent()) {
            throw new Exception("No branch found");
        }
        return branch.get();
    }

    @Transactional(readOnly = true)
    public PosSettingsResponse getPosSettings() throws Exception {
        return convertToPosDTO(getSingleBranch());
    }

    @Transactional
    public PosSettingsResponse updateAllPosSettings(
            String footerNote,
            String phoneNumber,
            MultipartFile receiptLogoFile) throws Exception {

        Branch branch = getSingleBranch();

        if (receiptLogoFile != null && !receiptLogoFile.isEmpty())
            branch.setReceiptLogo(uploadFile(receiptLogoFile, "receiptlogo", branch.getName()));

        if (footerNote != null)
            branch.setFooterNote(footerNote);

        if (phoneNumber != null)
            branch.setPhoneNumber(phoneNumber);

        Branch updated = branchRepository.save(branch);

        ActivityLogger.log(
                TenantContext.getTenant(),
                null,
                "POS Settings Updated: " + branch.getName(),
                "");

        return convertToPosDTO(updated);
    }

    private PosSettingsResponse convertToPosDTO(Branch branch) {
        PosSettingsResponse dto = new PosSettingsResponse();
        dto.setBranchId(branch.getId());
        dto.setBranchName(branch.getName());
        dto.setReceiptLogo(branch.getReceiptLogo());
        dto.setFooterNote(branch.getFooterNote());
        dto.setPhoneNumber(branch.getPhoneNumber());
        return dto;
    }
}