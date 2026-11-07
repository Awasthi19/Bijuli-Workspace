package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseReturnRegisterRequest;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseReturnRegisterListResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseReturnRegisterResponse;
import com.psi.Bijuli_Workspace.enums.AuditAction;
import com.psi.Bijuli_Workspace.model.IrdPurchaseReturnRegisterEntry;
import com.psi.Bijuli_Workspace.repository.IrdPurchaseReturnRegisterRepository;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Service
public class IrdPurchaseReturnRegisterService {
    private final IrdPurchaseReturnRegisterRepository repository;
    private final AuditTrailService auditTrailService;
    private final BranchRepository branchRepository;
    private final NumberGenerator numberGenerator;

    public IrdPurchaseReturnRegisterService(IrdPurchaseReturnRegisterRepository repository,
            AuditTrailService auditTrailService, BranchRepository branchRepository, NumberGenerator numberGenerator) {
        this.repository = repository;
        this.auditTrailService = auditTrailService;
        this.branchRepository = branchRepository;
        this.numberGenerator = numberGenerator;
    }

    @Transactional(readOnly = true)
    public List<IrdPurchaseReturnRegisterResponse> search(Integer bsYear, Integer bsMonth) {
        validatePeriod(bsMonth);
        return repository.search(bsYear, bsMonth).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public IrdPurchaseReturnRegisterListResponse getRegister(Integer bsYear, Integer bsMonth) {
        Branch branch = branchRepository.findTopByOrderByIdAsc().orElse(null);
        return new IrdPurchaseReturnRegisterListResponse(
                branch == null ? null : branch.getName(),
                branch == null ? null : branch.getPanNumber(),
                search(bsYear, bsMonth));
    }

    @Transactional
    public IrdPurchaseReturnRegisterResponse create(IrdPurchaseReturnRegisterRequest request) {
        validatePeriod(request.bsMonth());
        IrdPurchaseReturnRegisterEntry entry = new IrdPurchaseReturnRegisterEntry();
        entry.setPurchaseReturnNumber(numberGenerator.generatePurchaseReturnNumber());
        copy(request, entry);
        IrdPurchaseReturnRegisterEntry saved = repository.save(entry);
        auditTrailService.record(AuditAction.PURCHASE_RETURNED, currentUser(), saved.getPurchaseReturnNumber(),
                saved.getTotalReturnValue(), saved.getSupplierName(), saved.getSupplierPan(), null);
        return toResponse(saved);
    }

    @Transactional
    public IrdPurchaseReturnRegisterResponse update(Long id, IrdPurchaseReturnRegisterRequest request) {
        validatePeriod(request.bsMonth());
        IrdPurchaseReturnRegisterEntry entry = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase return register row not found: " + id));
        copy(request, entry);
        return toResponse(repository.save(entry));
    }

    @Transactional
    public void delete(Long id) {
        IrdPurchaseReturnRegisterEntry entry = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase return register row not found: " + id));
        repository.delete(entry);
        auditTrailService.record(AuditAction.PURCHASE_DELETED, currentUser(), entry.getPurchaseReturnNumber(),
                entry.getTotalReturnValue(), entry.getSupplierName(), entry.getSupplierPan(), null);
    }

    private void copy(IrdPurchaseReturnRegisterRequest request, IrdPurchaseReturnRegisterEntry entry) {
        entry.setDate(request.date());
        entry.setInvoiceNumber(request.invoiceNumber());
        entry.setCustomsDeclarationNumber(request.customsDeclarationNumber());
        entry.setSupplierName(request.supplierName());
        entry.setSupplierPan(request.supplierPan());
        entry.setReturnedGoodsOrServicesDescription(request.returnedGoodsOrServicesDescription());
        entry.setQuantity(request.quantity());
        entry.setUnit(request.unit());
        entry.setTotalReturnValue(request.totalReturnValue());
        entry.setExemptReturnValue(request.exemptReturnValue());
        entry.setTaxableReturnValue(request.taxableReturnValue());
        entry.setTaxableReturnTax(request.taxableReturnTax());
        entry.setTaxableImportReturnValue(request.taxableImportReturnValue());
        entry.setTaxableImportReturnTax(request.taxableImportReturnTax());
        entry.setCapitalTaxableReturnValue(request.capitalTaxableReturnValue());
        entry.setCapitalTaxableReturnTax(request.capitalTaxableReturnTax());
        entry.setBsYear(request.bsYear());
        entry.setBsMonth(request.bsMonth());
    }

    private IrdPurchaseReturnRegisterResponse toResponse(IrdPurchaseReturnRegisterEntry e) {
        return new IrdPurchaseReturnRegisterResponse(e.getId(), e.getPurchaseReturnNumber(), e.getDate(), e.getInvoiceNumber(),
                e.getCustomsDeclarationNumber(), e.getSupplierName(), e.getSupplierPan(),
                e.getReturnedGoodsOrServicesDescription(), e.getQuantity(), e.getUnit(),
                e.getTotalReturnValue(), e.getExemptReturnValue(), e.getTaxableReturnValue(),
                e.getTaxableReturnTax(), e.getTaxableImportReturnValue(), e.getTaxableImportReturnTax(),
                e.getCapitalTaxableReturnValue(), e.getCapitalTaxableReturnTax(), e.getBsYear(), e.getBsMonth(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    private void validatePeriod(Integer bsMonth) {
        if (bsMonth != null && (bsMonth < 1 || bsMonth > 12)) {
            throw new IllegalArgumentException("bsMonth must be between 1 and 12");
        }
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "system" : authentication.getName();
    }
}
