package com.psi.Bijuli_Workspace.dto;

public class AmpereRatingDTO {
    private Long id;
    // Add only the fields you want to expose
    // For example:
    private String ampereRating;
    
    // Constructors
    public AmpereRatingDTO() {}
    
    public AmpereRatingDTO(Long id, String ampereRating) {
        this.id = id;
        this.ampereRating = ampereRating;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAmpereRating() { return ampereRating; }
    public void setAmpereRating(String ampereRating) { this.ampereRating = ampereRating; }
}
