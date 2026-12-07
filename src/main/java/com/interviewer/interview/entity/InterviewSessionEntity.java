package com.interviewer.interview.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "interview_sessions")
public class InterviewSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "round_type", nullable = false)
    private String roundType;

    @Column(name = "interviewer_key", nullable = false)
    private String interviewerKey;

    private String difficulty;
    private String language;

    @Column(name = "company_tag")
    private String companyTag;

    @Column(name = "topic_tag")
    private String topicTag;

    @Column(name = "jd_text")
    private String jdText;

    @Column(name = "problem_id")
    private UUID problemId;

    @Column(name = "livekit_room", unique = true)
    private String livekitRoom;

    @Column(nullable = false)
    private String status = "created";

    @Column(name = "end_reason")
    private String endReason;

    @Column(name = "duration_s")
    private Integer durationS;

    @Column(name = "audio_recording_url")
    private String audioRecordingUrl;

    @Column(name = "final_code")
    private String finalCode;

    @Column(name = "stt_inr")
    private BigDecimal sttInr;

    @Column(name = "llm_inr")
    private BigDecimal llmInr;

    @Column(name = "tts_inr")
    private BigDecimal ttsInr;

    @Column(name = "report_inr")
    private BigDecimal reportInr;

    @Column(name = "tokens_in")
    private Integer tokensIn;

    @Column(name = "tokens_out")
    private Integer tokensOut;

    @Column(name = "user_rating")
    private Integer userRating;

    @Column(name = "user_comment")
    private String userComment;

    @Column(name = "connect_error")
    private String connectError;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "ended_at")
    private Instant endedAt;

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }
    public String getInterviewerKey() { return interviewerKey; }
    public void setInterviewerKey(String interviewerKey) { this.interviewerKey = interviewerKey; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getCompanyTag() { return companyTag; }
    public void setCompanyTag(String companyTag) { this.companyTag = companyTag; }
    public String getTopicTag() { return topicTag; }
    public void setTopicTag(String topicTag) { this.topicTag = topicTag; }
    public String getJdText() { return jdText; }
    public void setJdText(String jdText) { this.jdText = jdText; }
    public UUID getProblemId() { return problemId; }
    public void setProblemId(UUID problemId) { this.problemId = problemId; }
    public String getLivekitRoom() { return livekitRoom; }
    public void setLivekitRoom(String livekitRoom) { this.livekitRoom = livekitRoom; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getEndReason() { return endReason; }
    public void setEndReason(String endReason) { this.endReason = endReason; }
    public Integer getDurationS() { return durationS; }
    public void setDurationS(Integer durationS) { this.durationS = durationS; }
    public String getAudioRecordingUrl() { return audioRecordingUrl; }
    public void setAudioRecordingUrl(String audioRecordingUrl) { this.audioRecordingUrl = audioRecordingUrl; }
    public String getFinalCode() { return finalCode; }
    public void setFinalCode(String finalCode) { this.finalCode = finalCode; }
    public BigDecimal getSttInr() { return sttInr; }
    public void setSttInr(BigDecimal sttInr) { this.sttInr = sttInr; }
    public BigDecimal getLlmInr() { return llmInr; }
    public void setLlmInr(BigDecimal llmInr) { this.llmInr = llmInr; }
    public BigDecimal getTtsInr() { return ttsInr; }
    public void setTtsInr(BigDecimal ttsInr) { this.ttsInr = ttsInr; }
    public BigDecimal getReportInr() { return reportInr; }
    public void setReportInr(BigDecimal reportInr) { this.reportInr = reportInr; }
    public Integer getTokensIn() { return tokensIn; }
    public void setTokensIn(Integer tokensIn) { this.tokensIn = tokensIn; }
    public Integer getTokensOut() { return tokensOut; }
    public void setTokensOut(Integer tokensOut) { this.tokensOut = tokensOut; }
    public Integer getUserRating() { return userRating; }
    public void setUserRating(Integer userRating) { this.userRating = userRating; }
    public String getUserComment() { return userComment; }
    public void setUserComment(String userComment) { this.userComment = userComment; }
    public String getConnectError() { return connectError; }
    public void setConnectError(String connectError) { this.connectError = connectError; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant endedAt) { this.endedAt = endedAt; }
}
