package com.interviewer.resume.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "resumes")
public class ResumeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String filename;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "storage_key", nullable = false)
    private String storageKey;

    @Column(name = "extracted_text")
    private String extractedText;

    @Column(nullable = false)
    private boolean experienced = false;

    @Column(name = "ats_score")
    private Integer atsScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ats_checks_json", columnDefinition = "jsonb")
    private String atsChecksJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ats_suggestions_json", columnDefinition = "jsonb")
    private String atsSuggestionsJson;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public String getStorageKey() { return storageKey; }
    public void setStorageKey(String storageKey) { this.storageKey = storageKey; }
    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }
    public boolean isExperienced() { return experienced; }
    public void setExperienced(boolean experienced) { this.experienced = experienced; }
    public Integer getAtsScore() { return atsScore; }
    public void setAtsScore(Integer atsScore) { this.atsScore = atsScore; }
    public String getAtsChecksJson() { return atsChecksJson; }
    public void setAtsChecksJson(String atsChecksJson) { this.atsChecksJson = atsChecksJson; }
    public String getAtsSuggestionsJson() { return atsSuggestionsJson; }
    public void setAtsSuggestionsJson(String atsSuggestionsJson) { this.atsSuggestionsJson = atsSuggestionsJson; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
