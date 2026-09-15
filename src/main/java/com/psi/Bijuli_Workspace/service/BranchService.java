package com.psi.Bijuli_Workspace.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.dto.BranchResponse;
import com.psi.Bijuli_Workspace.dto.PosSettingsResponse;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@Service
public class BranchService {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private TenantProperties tenantProperties;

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
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        List<Branch> branches = branchRepository.findAll();
        return branches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BranchResponse upsertBranch(String tenantId, Branch branchDetails) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        long count = branchRepository.count();
        if (count > 1) {
            throw new Exception("Data integrity error: multiple branch records found. Clean up duplicates first.");
        }

        Optional<Branch> existing = branchRepository.findTopByOrderByIdAsc();
        Branch branch = existing.orElse(new Branch());

        if (!existing.isPresent() && (branchDetails.getName() == null || branchDetails.getAddress() == null)) {
            throw new Exception("Branch name and address are required");
        }

        if (branchDetails.getName() != null) branch.setName(branchDetails.getName());
        if (branchDetails.getAddress() != null) branch.setAddress(branchDetails.getAddress());
        if (branchDetails.getEmail() != null) branch.setEmail(branchDetails.getEmail());
        if (branchDetails.getMobile() != null) branch.setMobile(branchDetails.getMobile());
        if (branchDetails.getPanNumber() != null) branch.setPanNumber(branchDetails.getPanNumber());
        if (branchDetails.getFooterNote() != null) branch.setFooterNote(branchDetails.getFooterNote());
        if (branchDetails.getPhoneNumber() != null) branch.setPhoneNumber(branchDetails.getPhoneNumber());
        if (branchDetails.getHasOfficeReceiptCopy() != null) branch.setHasOfficeReceiptCopy(branchDetails.getHasOfficeReceiptCopy());
        if (branchDetails.getVatEnabled() != null) branch.setVatEnabled(branchDetails.getVatEnabled());

        if (!existing.isPresent()) {
            branch.setPhoto(null);
            branch.setLogo(null);
            branch.setTitlephoto(null);
            branch.setReceiptLogo(null);
        }

        Branch saved = branchRepository.save(branch);
        ActivityLogger.log(tenantId, null,
                (existing.isPresent() ? "Branch Updated: " : "Branch Created: ") + saved.getName(), "");
        return convertToDTO(saved);
    }

    @Transactional
    public BranchResponse updateBranchPhotos(
            String tenantId,
            MultipartFile photoFile,
            MultipartFile logoFile,
            MultipartFile titlePhotoFile,
            MultipartFile receiptLogoFile) throws Exception {

        if (!tenantProperties.isValidTenant(tenantId)) {
            throw new Exception("Invalid tenant ID");
        }

        Branch branch = getSingleBranch();

        if (photoFile != null && !photoFile.isEmpty())
            branch.setPhoto(uploadFile(photoFile, "photo", branch.getName()));

        if (logoFile != null && !logoFile.isEmpty())
            branch.setLogo(uploadFile(logoFile, "logo", branch.getName()));

        if (titlePhotoFile != null && !titlePhotoFile.isEmpty())
            branch.setTitlephoto(uploadFile(titlePhotoFile, "titlephoto", branch.getName()));

        if (receiptLogoFile != null && !receiptLogoFile.isEmpty())
            branch.setReceiptLogo(uploadFile(receiptLogoFile, "receiptlogo", branch.getName()));

        Branch updatedBranch = branchRepository.save(branch);
        ActivityLogger.log(tenantId, null, "Branch Photos Updated: " + branch.getName(), "");

        return convertToDTO(updatedBranch);
    }

    @Transactional
    public void deleteBranch(String tenantId, Long id) throws Exception {
        if (!tenantProperties.isValidTenant(tenantId)) {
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
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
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
        dto.setPanNumber(branch.getPanNumber());
        dto.setFooterNote(branch.getFooterNote());
        dto.setPhoneNumber(branch.getPhoneNumber());
        dto.setReceiptLogo(branch.getReceiptLogo());
        dto.setHasOfficeReceiptCopy(branch.getHasOfficeReceiptCopy());
        dto.setVatEnabled(branch.getVatEnabled());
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
    public Boolean getHasOfficeReceiptCopy() throws Exception {
        return getSingleBranch().getHasOfficeReceiptCopy();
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

        if (footerNote != null) branch.setFooterNote(footerNote);
        if (phoneNumber != null) branch.setPhoneNumber(phoneNumber);

        if (receiptLogoFile != null && !receiptLogoFile.isEmpty())
            branch.setReceiptLogo(uploadFile(receiptLogoFile, "receiptlogo", branch.getName()));

        Branch saved = branchRepository.save(branch);
        ActivityLogger.log(null, null, "POS Settings Updated: " + branch.getName(), "");
        return convertToPosDTO(saved);
    }

    private PosSettingsResponse convertToPosDTO(Branch branch) {
        PosSettingsResponse dto = new PosSettingsResponse();
        dto.setBranchId(branch.getId());
        dto.setBranchName(branch.getName());
        dto.setReceiptLogo(branch.getReceiptLogo());
        dto.setFooterNote(branch.getFooterNote());
        dto.setPhoneNumber(branch.getPhoneNumber());
        dto.setVatEnabled(branch.getVatEnabled());
        return dto;
    }
}
