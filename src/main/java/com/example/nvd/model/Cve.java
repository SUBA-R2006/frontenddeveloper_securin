package com.example.nvd.model;



import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cves")
public class Cve {

    @Id
    private String cveId;

    private String sourceIdentifier;

    private LocalDateTime published;

    private LocalDateTime lastModified;

    private Double baseScore;

    @Column(length = 5000)
    private String description;

    public Cve() {}

    public Cve(String cveId, String sourceIdentifier,
               LocalDateTime published,
               LocalDateTime lastModified,
               Double baseScore,
               String description) {
        this.cveId = cveId;
        this.sourceIdentifier = sourceIdentifier;
        this.published = published;
        this.lastModified = lastModified;
        this.baseScore = baseScore;
        this.description = description;
    }

    // Getters & Setters

    public String getCveId() { return cveId; }
    public void setCveId(String cveId) { this.cveId = cveId; }

    public String getSourceIdentifier() { return sourceIdentifier; }
    public void setSourceIdentifier(String sourceIdentifier) { this.sourceIdentifier = sourceIdentifier; }

    public LocalDateTime getPublished() { return published; }
    public void setPublished(LocalDateTime published) { this.published = published; }

    public LocalDateTime getLastModified() { return lastModified; }
    public void setLastModified(LocalDateTime lastModified) { this.lastModified = lastModified; }

    public Double getBaseScore() { return baseScore; }
    public void setBaseScore(Double baseScore) { this.baseScore = baseScore; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}