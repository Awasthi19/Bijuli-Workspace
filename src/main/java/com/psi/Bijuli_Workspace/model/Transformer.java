package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transformer")
public class Transformer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String transformerName;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTransformerName() { return transformerName; }
    public void setTransformerName(String transformerName) { this.transformerName = transformerName; }

    // constructor
    public Transformer() { }
    public Transformer(Long id, String transformerName) {
        this.id = id;
        this.transformerName = transformerName;
    }
    

}
