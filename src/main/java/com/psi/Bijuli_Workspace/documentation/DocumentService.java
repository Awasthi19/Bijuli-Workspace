package com.psi.Bijuli_Workspace.documentation;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.documentation.DocumentDto.DocumentRequest;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.DocumentResponse;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.DocumentSummary;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.TemplateRequest;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.TemplateResponse;
import com.psi.Bijuli_Workspace.documentation.DocumentRecord.DocumentStatus;

@Service
@Transactional
public class DocumentService {

    private static final Path TEMPLATE_HEADER_UPLOAD_DIR = Paths.get("uploads", "document-templates");

    private final DocumentTemplateRepository templateRepo;
    private final DocumentRecordRepository documentRepo;

    public DocumentService(DocumentTemplateRepository templateRepo, DocumentRecordRepository documentRepo) {
        this.templateRepo = templateRepo;
        this.documentRepo = documentRepo;
    }

    // ── Templates ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TemplateResponse> getAllActiveTemplates() {
        return templateRepo.findByActiveTrueOrderByTemplateNameAsc()
                .stream().map(this::toTemplateResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TemplateResponse> getAllTemplates() {
        return templateRepo.findAll().stream().map(this::toTemplateResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TemplateResponse getTemplate(Long id) {
        return toTemplateResponse(findTemplate(id));
    }

    public TemplateResponse createTemplate(TemplateRequest req) {
        DocumentTemplate t = new DocumentTemplate();
        t.setTemplateName(req.getTemplateName());
        t.setFieldsJson(req.getFieldsJson());
        t.setHeaderImageUrl(req.getHeaderImageUrl());

        return toTemplateResponse(templateRepo.save(t));
    }

    public TemplateResponse updateTemplate(Long id, TemplateRequest req) {
        DocumentTemplate t = findTemplate(id);
        t.setTemplateName(req.getTemplateName());
        t.setFieldsJson(req.getFieldsJson());
        t.setHeaderImageUrl(req.getHeaderImageUrl());
        return toTemplateResponse(templateRepo.save(t));
    }

    public void toggleTemplateActive(Long id) {
        DocumentTemplate t = findTemplate(id);
        t.setActive(!t.isActive());
        templateRepo.save(t);
    }

    public TemplateResponse uploadTemplateHeaderImage(Long id, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new RuntimeException("Header image file is required");
        }

        String contentType = image.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files are allowed");
        }

        try {
            Files.createDirectories(TEMPLATE_HEADER_UPLOAD_DIR);

            String originalName = image.getOriginalFilename();
            String extension = "";
            if (originalName != null) {
                int dotIndex = originalName.lastIndexOf('.');
                if (dotIndex >= 0) {
                    extension = originalName.substring(dotIndex);
                }
            }

            String safeFileName = "template-header-" + id + "-" + UUID.randomUUID() + extension;
            Path destination = TEMPLATE_HEADER_UPLOAD_DIR.resolve(safeFileName);
            Files.copy(image.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            DocumentTemplate template = findTemplate(id);
            template.setHeaderImageUrl("/uploads/document-templates/" + safeFileName);
            return toTemplateResponse(templateRepo.save(template));
        } catch (Exception ex) {
            throw new RuntimeException("Failed to upload template header image: " + ex.getMessage(), ex);
        }
    }

    public TemplateResponse clearTemplateHeaderImage(Long id) {
        DocumentTemplate template = findTemplate(id);
        template.setHeaderImageUrl(null);
        return toTemplateResponse(templateRepo.save(template));
    }

    // ── Documents ──────────────────────────────────────────────────────────────

    public DocumentResponse createDocument(DocumentRequest req) {
        DocumentTemplate template = findTemplate(req.getTemplateId());
        DocumentRecord doc = new DocumentRecord();
        doc.setTitle(req.getTitle());
        doc.setTemplate(template);
        doc.setFieldValuesJson(req.getFieldValuesJson());
        doc.setStatus(req.getStatus() != null ? req.getStatus() : DocumentStatus.DRAFT);
        return toDocumentResponse(documentRepo.save(doc));
    }

    public DocumentResponse updateDocument(Long id, DocumentRequest req) {
        DocumentRecord doc = findDocument(id);
        doc.setTitle(req.getTitle());
        doc.setFieldValuesJson(req.getFieldValuesJson());
        if (req.getStatus() != null)
            doc.setStatus(req.getStatus());
        return toDocumentResponse(documentRepo.save(doc));
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocument(Long id) {
        return toDocumentResponse(findDocument(id));
    }

    @Transactional(readOnly = true)
    public Page<DocumentSummary> searchDocuments(DocumentStatus status, Long templateId,
            String search, Pageable pageable) {

        
        if (search != null && search.trim().isEmpty()) {
            search = null;
        }

        return documentRepo.search(status, templateId, search, pageable)
                .map(this::toSummary);
    }

    public void deleteDocument(Long id) {
        if (!documentRepo.existsById(id))
            throw new RuntimeException("Document not found: " + id);
        documentRepo.deleteById(id);
    }

    public DocumentResponse finalizeDocument(Long id) {
        DocumentRecord doc = findDocument(id);
        doc.setStatus(DocumentStatus.FINAL);
        return toDocumentResponse(documentRepo.save(doc));
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    private DocumentTemplate findTemplate(Long id) {
        return templateRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found: " + id));
    }

    private DocumentRecord findDocument(Long id) {
        return documentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found: " + id));
    }

    private TemplateResponse toTemplateResponse(DocumentTemplate t) {
        TemplateResponse response = new TemplateResponse();
        response.setId(t.getId());
        response.setTemplateName(t.getTemplateName());
        response.setFieldsJson(t.getFieldsJson());
        response.setHeaderImageUrl(t.getHeaderImageUrl());
        response.setActive(t.isActive());
        response.setCreatedAt(t.getCreatedAt());
        response.setUpdatedAt(t.getUpdatedAt());
        return response;
    }

    private DocumentResponse toDocumentResponse(DocumentRecord d) {
        DocumentTemplate t = d.getTemplate();
        DocumentResponse response = new DocumentResponse();
        response.setId(d.getId());
        response.setTitle(d.getTitle());
        response.setTemplateId(t.getId());
        response.setTemplateName(t.getTemplateName());
        response.setFieldsJson(t.getFieldsJson());
        response.setFieldValuesJson(d.getFieldValuesJson());
        response.setStatus(d.getStatus());
        response.setCreatedAt(d.getCreatedAt());
        response.setUpdatedAt(d.getUpdatedAt());
        return response;
    }

    private DocumentSummary toSummary(DocumentRecord d) {
        DocumentSummary summary = new DocumentSummary();
        summary.setId(d.getId());
        summary.setTitle(d.getTitle());
        summary.setTemplateName(d.getTemplate().getTemplateName());
        summary.setStatus(d.getStatus());
        summary.setCreatedAt(d.getCreatedAt());
        summary.setUpdatedAt(d.getUpdatedAt());
        return summary;
    }
}
