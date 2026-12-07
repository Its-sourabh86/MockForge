package com.interviewer.evaluation.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "session_reports")
public class SessionReportEntity {

    @Id
    @Column(name = "session_id")
    private UUID sessionId;

    @Column(nullable = false)
    private String status = "writing";

    @Column(name = "unavailable_reason")
    private String unavailableReason;

    private Integer score;
    private String verdict;

    @Column(name = "verdict_note")
    private String verdictNote;

    private String summary;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "skills_json", columnDefinition = "jsonb")
    private String skillsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "went_well_json", columnDefinition = "jsonb")
    private String wentWellJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "went_wrong_json", columnDefinition = "jsonb")
    private String wentWrongJson;

    @Column(name = "conduct_rating")
    private String conductRating;

    @Column(name = "conduct_remarks")
    private String conductRemarks;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "next_steps_json", columnDefinition = "jsonb")
    private String nextStepsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "speech_metrics_json", columnDefinition = "jsonb")
    private String speechMetricsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "extra_json", columnDefinition = "jsonb")
    private String extraJson;

    @Column(name = "rank_before")
    private String rankBefore;

    @Column(name = "rank_after")
    private String rankAfter;

    @Column(name = "points_before")
    private Integer pointsBefore;

    @Column(name = "points_after")
    private Integer pointsAfter;

    @Column(name = "points_delta")
    private Integer pointsDelta;

    @Column(nullable = false)
    private boolean promoted = false;

    @Column(nullable = false)
    private boolean demoted = false;

    @Column(name = "at_risk", nullable = false)
    private boolean atRisk = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "ready_at")
    private Instant readyAt;

    public UUID getSessionId() { return sessionId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getUnavailableReason() { return unavailableReason; }
    public void setUnavailableReason(String unavailableReason) { this.unavailableReason = unavailableReason; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    public String getVerdictNote() { return verdictNote; }
    public void setVerdictNote(String verdictNote) { this.verdictNote = verdictNote; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getSkillsJson() { return skillsJson; }
    public void setSkillsJson(String skillsJson) { this.skillsJson = skillsJson; }
    public String getWentWellJson() { return wentWellJson; }
    public void setWentWellJson(String wentWellJson) { this.wentWellJson = wentWellJson; }
    public String getWentWrongJson() { return wentWrongJson; }
    public void setWentWrongJson(String wentWrongJson) { this.wentWrongJson = wentWrongJson; }
    public String getConductRating() { return conductRating; }
    public void setConductRating(String conductRating) { this.conductRating = conductRating; }
    public String getConductRemarks() { return conductRemarks; }
    public void setConductRemarks(String conductRemarks) { this.conductRemarks = conductRemarks; }
    public String getNextStepsJson() { return nextStepsJson; }
    public void setNextStepsJson(String nextStepsJson) { this.nextStepsJson = nextStepsJson; }
    public String getSpeechMetricsJson() { return speechMetricsJson; }
    public void setSpeechMetricsJson(String speechMetricsJson) { this.speechMetricsJson = speechMetricsJson; }
    public String getExtraJson() { return extraJson; }
    public void setExtraJson(String extraJson) { this.extraJson = extraJson; }
    public String getRankBefore() { return rankBefore; }
    public void setRankBefore(String rankBefore) { this.rankBefore = rankBefore; }
    public String getRankAfter() { return rankAfter; }
    public void setRankAfter(String rankAfter) { this.rankAfter = rankAfter; }
    public Integer getPointsBefore() { return pointsBefore; }
    public void setPointsBefore(Integer pointsBefore) { this.pointsBefore = pointsBefore; }
    public Integer getPointsAfter() { return pointsAfter; }
    public void setPointsAfter(Integer pointsAfter) { this.pointsAfter = pointsAfter; }
    public Integer getPointsDelta() { return pointsDelta; }
    public void setPointsDelta(Integer pointsDelta) { this.pointsDelta = pointsDelta; }
    public boolean isPromoted() { return promoted; }
    public void setPromoted(boolean promoted) { this.promoted = promoted; }
    public boolean isDemoted() { return demoted; }
    public void setDemoted(boolean demoted) { this.demoted = demoted; }
    public boolean isAtRisk() { return atRisk; }
    public void setAtRisk(boolean atRisk) { this.atRisk = atRisk; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadyAt() { return readyAt; }
    public void setReadyAt(Instant readyAt) { this.readyAt = readyAt; }
}
