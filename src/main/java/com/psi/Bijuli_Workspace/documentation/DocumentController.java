package com.psi.Bijuli_Workspace.documentation;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.documentation.DocumentDto.DocumentRequest;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.DocumentResponse;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.DocumentSummary;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.TemplateRequest;
import com.psi.Bijuli_Workspace.documentation.DocumentDto.TemplateResponse;
import com.psi.Bijuli_Workspace.documentation.DocumentRecord.DocumentStatus;

@RestController
@RequestMapping("/api/documentation")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    // ── Templates ──────────────────────────────────────────────────────────────

    /** Returns only active templates (for officials filling documents) */
    @GetMapping("/templates")
    public ResponseEntity<List<TemplateResponse>> getActiveTemplates() {
        return ResponseEntity.ok(service.getAllActiveTemplates());
    }

    /** Returns all templates including inactive (for admin management) */
    @GetMapping("/templates/all")
    public ResponseEntity<List<TemplateResponse>> getAllTemplates() {
        return ResponseEntity.ok(service.getAllTemplates());
    }

    @GetMapping("/templates/{id}")
    public ResponseEntity<TemplateResponse> getTemplate(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTemplate(id));
    }

    @PostMapping("/templates")
    public ResponseEntity<TemplateResponse> createTemplate(@RequestBody TemplateRequest req) {
        return ResponseEntity.ok(service.createTemplate(req));
    }

    @PutMapping("/templates/{id}")
    public ResponseEntity<TemplateResponse> updateTemplate(
            @PathVariable Long id, @RequestBody TemplateRequest req) {
        return ResponseEntity.ok(service.updateTemplate(id, req));
    }

    @PatchMapping("/templates/{id}/toggle")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        service.toggleTemplateActive(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/templates/{id}/header-image", consumes = "multipart/form-data")
    public ResponseEntity<TemplateResponse> uploadTemplateHeaderImage(
            @PathVariable Long id,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        MultipartFile upload = file != null && !file.isEmpty() ? file : photo;
        return ResponseEntity.ok(service.uploadTemplateHeaderImage(id, upload));
    }

    @PatchMapping("/templates/{id}/header-image/clear")
    public ResponseEntity<TemplateResponse> clearTemplateHeaderImage(@PathVariable Long id) {
        return ResponseEntity.ok(service.clearTemplateHeaderImage(id));
    }

    // ── Documents ──────────────────────────────────────────────────────────────

    @PostMapping("/documents")
    public ResponseEntity<DocumentResponse> createDocument(@RequestBody DocumentRequest req) {
        return ResponseEntity.ok(service.createDocument(req));
    }

    @PutMapping("/documents/{id}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable Long id, @RequestBody DocumentRequest req) {
        return ResponseEntity.ok(service.updateDocument(id, req));
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDocument(id));
    }

    @GetMapping("/documents")
    public ResponseEntity<Page<DocumentSummary>> searchDocuments(
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) Long templateId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                service.searchDocuments(status, templateId, search, PageRequest.of(page, size)));
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        service.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/documents/{id}/finalize")
    public ResponseEntity<DocumentResponse> finalizeDocument(@PathVariable Long id) {
        return ResponseEntity.ok(service.finalizeDocument(id));
    }
}
