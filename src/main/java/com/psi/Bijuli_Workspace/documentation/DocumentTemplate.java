package com.psi.Bijuli_Workspace.documentation;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "document_templates")
public class DocumentTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String templateName;

    @Column(name = "header_image_url")
    private String headerImageUrl;

    /**
     * Canvas: A4 at 96dpi = 794 x 1123 px.
     *
     * JSON array of field objects. Each field:
     * {
     * "id": "uuid",
     * "type": "text" | "textarea",
     * "label": "Subject",
     * "placeholder": "Enter subject...",
     * "required": true,
     * "x": 120, // px from canvas left
     * "y": 240, // px from canvas top
     * "width": 500, // px
     * "height": 36, // px
     * "style": {
     * "fontFamily": "Times New Roman",
     * "fontSize": 13,
     * "fontWeight": "bold",
     * "fontStyle": "normal",
     * "textDecoration": "underline",
     * "textAlign": "center",
     * "color": "#000000",
     * "lineHeight": 1.8,
     * "borderStyle": "bottom" | "full" | "none"
     * }
     * }
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String fieldsJson;

    private boolean active = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public DocumentTemplate() {
    }

    public DocumentTemplate(Long id, String templateName, String fieldsJson,
            String headerImageUrl, boolean active,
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

    public String getHeaderImageUrl() {
        return headerImageUrl;
    }

    public void setHeaderImageUrl(String headerImageUrl) {
        this.headerImageUrl = headerImageUrl;
    }

    public String getFieldsJson() {
        return fieldsJson;
    }

    public void setFieldsJson(String fieldsJson) {
        this.fieldsJson = fieldsJson;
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
