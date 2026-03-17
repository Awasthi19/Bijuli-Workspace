package com.psi.Bijuli_Workspace.documentation;

import java.time.LocalDateTime;

import com.psi.Bijuli_Workspace.documentation.DocumentRecord.DocumentStatus;

public class DocumentDto {

    // ─── Template ─────────────────────────────────────────────────────────────

    public static class TemplateResponse {
        private Long id;
        private String templateName;
        private String fieldsJson; // raw JSON array — frontend parses this
        private String headerImageUrl;
        private boolean active;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public TemplateResponse() {
        }

        public TemplateResponse(Long id, String templateName,
                String fieldsJson, String headerImageUrl, boolean active,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.templateName = templateName;
            this.fieldsJson = fieldsJson;
            this.headerImageUrl = headerImageUrl;
            this.active = active;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTemplateName() {
            return templateName;
        }

        public void setTemplateName(String templateName) {
            this.templateName = templateName;
        }

        public String getFieldsJson() {
            return fieldsJson;
        }

        public void setFieldsJson(String fieldsJson) {
            this.fieldsJson = fieldsJson;
        }

        public String getHeaderImageUrl() {
            return headerImageUrl;
        }

        public void setHeaderImageUrl(String headerImageUrl) {
            this.headerImageUrl = headerImageUrl;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class TemplateRequest {
        private String templateName;
        private String fieldsJson;
        private String headerImageUrl;

        public TemplateRequest() {
        }

        public TemplateRequest(String templateName, String fieldsJson,
                String headerImageUrl) {
            this.templateName = templateName;
            this.fieldsJson = fieldsJson;
            this.headerImageUrl = headerImageUrl;
        }

        public String getTemplateName() {
            return templateName;
        }

        public void setTemplateName(String templateName) {
            this.templateName = templateName;
        }

        public String getFieldsJson() {
            return fieldsJson;
        }

        public void setFieldsJson(String fieldsJson) {
            this.fieldsJson = fieldsJson;
        }

        public String getHeaderImageUrl() {
            return headerImageUrl;
        }

        public void setHeaderImageUrl(String headerImageUrl) {
            this.headerImageUrl = headerImageUrl;
        }

    }

    // ─── Document ─────────────────────────────────────────────────────────────

    public static class DocumentRequest {
        private String title;
        private Long templateId;
        private String fieldValuesJson;
        private DocumentStatus status;

        public DocumentRequest() {
        }

        public DocumentRequest(String title, Long templateId, String fieldValuesJson, DocumentStatus status) {
            this.title = title;
            this.templateId = templateId;
            this.fieldValuesJson = fieldValuesJson;
            this.status = status;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Long getTemplateId() {
            return templateId;
        }

        public void setTemplateId(Long templateId) {
            this.templateId = templateId;
        }

        public String getFieldValuesJson() {
            return fieldValuesJson;
        }

        public void setFieldValuesJson(String fieldValuesJson) {
            this.fieldValuesJson = fieldValuesJson;
        }

        public DocumentStatus getStatus() {
            return status;
        }

        public void setStatus(DocumentStatus status) {
            this.status = status;
        }
    }

    public static class DocumentResponse {
        private Long id;
        private String title;
        private Long templateId;
        private String templateName;
        private String fieldsJson; // template fields definition
        private String fieldValuesJson; // actual values filled by official
        private DocumentStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public DocumentResponse() {
        }

        public DocumentResponse(Long id, String title, Long templateId, String templateName,
            String fieldsJson, String fieldValuesJson, DocumentStatus status,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.title = title;
            this.templateId = templateId;
            this.templateName = templateName;
            this.fieldsJson = fieldsJson;
            this.fieldValuesJson = fieldValuesJson;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Long getTemplateId() {
            return templateId;
        }

        public void setTemplateId(Long templateId) {
            this.templateId = templateId;
        }

        public String getTemplateName() {
            return templateName;
        }

        public void setTemplateName(String templateName) {
            this.templateName = templateName;
        }

        public String getFieldsJson() {
            return fieldsJson;
        }

        public void setFieldsJson(String fieldsJson) {
            this.fieldsJson = fieldsJson;
        }

        public String getFieldValuesJson() {
            return fieldValuesJson;
        }

        public void setFieldValuesJson(String fieldValuesJson) {
            this.fieldValuesJson = fieldValuesJson;
        }

        public DocumentStatus getStatus() {
            return status;
        }

        public void setStatus(DocumentStatus status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class DocumentSummary {
        private Long id;
        private String title;
        private String templateName;
        private DocumentStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public DocumentSummary() {
        }

        public DocumentSummary(Long id, String title, String templateName,
            DocumentStatus status, LocalDateTime createdAt,
                LocalDateTime updatedAt) {
            this.id = id;
            this.title = title;
            this.templateName = templateName;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getTemplateName() {
            return templateName;
        }

        public void setTemplateName(String templateName) {
            this.templateName = templateName;
        }

        public DocumentStatus getStatus() {
            return status;
        }

        public void setStatus(DocumentStatus status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }
}
