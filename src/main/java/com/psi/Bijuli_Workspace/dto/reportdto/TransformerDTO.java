package com.psi.Bijuli_Workspace.dto.reportdto;

public class TransformerDTO {
    private Long id;
    private String transformerName;

    // Constructors
    public TransformerDTO() {}

    public TransformerDTO(Long id, String transformerName) {
        this.id = id;
        this.transformerName = transformerName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTransformerName() { return transformerName; }
    public void setTransformerName(String transformerName) { this.transformerName = transformerName; }
    
}
