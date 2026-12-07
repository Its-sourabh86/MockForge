package com.interviewer.question.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "problems")
public class ProblemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(name = "round_type", nullable = false)
    private String roundType;

    @Column(nullable = false)
    private String difficulty;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "companies_json", nullable = false, columnDefinition = "jsonb")
    private String companiesJson = "[]";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "topics_json", nullable = false, columnDefinition = "jsonb")
    private String topicsJson = "[]";

    @Column(nullable = false)
    private String statement;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "examples_json", nullable = false, columnDefinition = "jsonb")
    private String examplesJson = "[]";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "constraints_json", nullable = false, columnDefinition = "jsonb")
    private String constraintsJson = "[]";

    @Column(name = "fixed_preamble")
    private String fixedPreamble;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "starter_code_json", nullable = false, columnDefinition = "jsonb")
    private String starterCodeJson = "{}";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "sample_tests_json", nullable = false, columnDefinition = "jsonb")
    private String sampleTestsJson = "[]";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hidden_tests_json", nullable = false, columnDefinition = "jsonb")
    private String hiddenTestsJson = "[]";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getCompaniesJson() { return companiesJson; }
    public void setCompaniesJson(String companiesJson) { this.companiesJson = companiesJson; }
    public String getTopicsJson() { return topicsJson; }
    public void setTopicsJson(String topicsJson) { this.topicsJson = topicsJson; }
    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }
    public String getExamplesJson() { return examplesJson; }
    public void setExamplesJson(String examplesJson) { this.examplesJson = examplesJson; }
    public String getConstraintsJson() { return constraintsJson; }
    public void setConstraintsJson(String constraintsJson) { this.constraintsJson = constraintsJson; }
    public String getFixedPreamble() { return fixedPreamble; }
    public void setFixedPreamble(String fixedPreamble) { this.fixedPreamble = fixedPreamble; }
    public String getStarterCodeJson() { return starterCodeJson; }
    public void setStarterCodeJson(String starterCodeJson) { this.starterCodeJson = starterCodeJson; }
    public String getSampleTestsJson() { return sampleTestsJson; }
    public void setSampleTestsJson(String sampleTestsJson) { this.sampleTestsJson = sampleTestsJson; }
    public String getHiddenTestsJson() { return hiddenTestsJson; }
    public void setHiddenTestsJson(String hiddenTestsJson) { this.hiddenTestsJson = hiddenTestsJson; }
    public Instant getCreatedAt() { return createdAt; }
}
