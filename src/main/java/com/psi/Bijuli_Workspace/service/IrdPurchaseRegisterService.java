package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseRegisterRequest;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseRegisterListResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseRegisterResponse;
import com.psi.Bijuli_Workspace.enums.AuditAction;
import com.psi.Bijuli_Workspace.model.IrdPurchaseRegisterEntry;
import com.psi.Bijuli_Workspace.repository.IrdPurchaseRegisterRepository;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Service
public class IrdPurchaseRegisterService {
    private final IrdPurchaseRegisterRepository repository;
    private final AuditTrailService auditTrailService;
    private final BranchRepository branchRepository;
    private final NumberGenerator numberGenerator;

    public IrdPurchaseRegisterService(IrdPurchaseRegisterRepository repository, AuditTrailService auditTrailService,
            BranchRepository branchRepository, NumberGenerator numberGenerator) {
        this.repository = repository;
        this.auditTrailService = auditTrailService;
        this.branchRepository = branchRepository;
        this.numberGenerator = numberGenerator;
    }

    @Transactional(readOnly = true)
    public List<IrdPurchaseRegisterResponse> search(Integer bsYear, Integer bsMonth) {
        validatePeriod(bsMonth);
        return repository.search(bsYear, bsMonth).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public IrdPurchaseRegisterListResponse getRegister(Integer bsYear, Integer bsMonth) {
        Branch branch = branchRepository.findTopByOrderByIdAsc().orElse(null);
        return new IrdPurchaseRegisterListResponse(
                branch == null ? null : branch.getName(),
                branch == null ? null : branch.getPanNumber(),
                search(bsYear, bsMonth));
    }

    @Transactional
    public IrdPurchaseRegisterResponse create(IrdPurchaseRegisterRequest request) {
        validatePeriod(request.bsMonth());
        IrdPurchaseRegisterEntry entry = new IrdPurchaseRegisterEntry();
        entry.setPurchaseNumber(numberGenerator.generatePurchaseNumber());
        copy(request, entry);
        IrdPurchaseRegisterEntry saved = repository.save(entry);
        auditTrailService.record(AuditAction.PURCHASE_CREATED, currentUser(), saved.getPurchaseNumber(),
                saved.getTotalPurchaseValue(), saved.getSupplierName(), saved.getSupplierPan(), null);
        return toResponse(saved);
    }

    @Transactional
    public IrdPurchaseRegisterResponse update(Long id, IrdPurchaseRegisterRequest request) {
        validatePeriod(request.bsMonth());
        IrdPurchaseRegisterEntry entry = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase register row not found: " + id));
        copy(request, entry);
        return toResponse(repository.save(entry));
    }

    @Transactional
    public void delete(Long id) {
        IrdPurchaseRegisterEntry entry = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase register row not found: " + id));
        repository.delete(entry);
        auditTrailService.record(AuditAction.PURCHASE_DELETED, currentUser(), entry.getPurchaseNumber(),
                entry.getTotalPurchaseValue(), entry.getSupplierName(), entry.getSupplierPan(), null);
    }

    private void copy(IrdPurchaseRegisterRequest request, IrdPurchaseRegisterEntry entry) {
        entry.setDate(request.date());
        entry.setInvoiceNumber(request.invoiceNumber());
        entry.setCustomsDeclarationNumber(request.customsDeclarationNumber());
        entry.setSupplierName(request.supplierName());
        entry.setSupplierPan(request.supplierPan());
        entry.setTotalPurchaseValue(request.totalPurchaseValue());
        entry.setExemptPurchaseValue(request.exemptPurchaseValue());
        entry.setTaxablePurchaseValue(request.taxablePurchaseValue());
        entry.setTaxablePurchaseTax(request.taxablePurchaseTax());
        entry.setTaxableImportValue(request.taxableImportValue());
        entry.setTaxableImportTax(request.taxableImportTax());
        entry.setCapitalTaxablePurchaseImportValue(request.capitalTaxablePurchaseImportValue());
        entry.setCapitalTaxablePurchaseImportTax(request.capitalTaxablePurchaseImportTax());
        entry.setBsYear(request.bsYear());
        entry.setBsMonth(request.bsMonth());
    }

    private IrdPurchaseRegisterResponse toResponse(IrdPurchaseRegisterEntry e) {
        return new IrdPurchaseRegisterResponse(e.getId(), e.getPurchaseNumber(), e.getDate(), e.getInvoiceNumber(),
                e.getCustomsDeclarationNumber(), e.getSupplierName(), e.getSupplierPan(),
                e.getTotalPurchaseValue(), e.getExemptPurchaseValue(), e.getTaxablePurchaseValue(),
                e.getTaxablePurchaseTax(), e.getTaxableImportValue(), e.getTaxableImportTax(),
                e.getCapitalTaxablePurchaseImportValue(), e.getCapitalTaxablePurchaseImportTax(),
                e.getBsYear(), e.getBsMonth(), e.getCreatedAt(), e.getUpdatedAt());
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
