package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "placement_drive_sessions")
public class PlacementDriveSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "company_id")
    private Long companyId;

    @Column(name = "company_name", nullable = false, length = 100)
    private String companyName;

    @Column(name = "role_title", nullable = false, length = 120)
    private String roleTitle;

    @Column(name = "current_stage", nullable = false, length = 30)
    private String currentStage = "APTITUDE"; // APTITUDE -> CODING -> TECHNICAL -> HR -> COMPLETED

    @Column(name = "aptitude_score")
    private Integer aptitudeScore;

    @Column(name = "coding_score")
    private Integer codingScore;

    @Column(name = "technical_score")
    private Integer technicalScore;

    @Column(name = "hr_score")
    private Integer hrScore;

    @Column(name = "overall_score")
    private Integer overallScore;

    @Column(length = 40)
    private String verdict;

    @Column(name = "coding_prompt", columnDefinition = "TEXT")
    private String codingPrompt;

    @Column(name = "coding_language", length = 20)
    private String codingLanguage = "JAVA";

    @Column(name = "coding_feedback", columnDefinition = "TEXT")
    private String codingFeedback;

    @Column(name = "technical_transcript", columnDefinition = "LONGTEXT")
    private String technicalTranscript;

    @Column(name = "technical_feedback", columnDefinition = "TEXT")
    private String technicalFeedback;

    @Column(name = "hr_transcript", columnDefinition = "LONGTEXT")
    private String hrTranscript;

    @Column(name = "hr_feedback", columnDefinition = "TEXT")
    private String hrFeedback;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public String getCurrentStage() { return currentStage; }
    public void setCurrentStage(String currentStage) { this.currentStage = currentStage; }
    public Integer getAptitudeScore() { return aptitudeScore; }
    public void setAptitudeScore(Integer aptitudeScore) { this.aptitudeScore = aptitudeScore; }
    public Integer getCodingScore() { return codingScore; }
    public void setCodingScore(Integer codingScore) { this.codingScore = codingScore; }
    public Integer getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(Integer technicalScore) { this.technicalScore = technicalScore; }
    public Integer getHrScore() { return hrScore; }
    public void setHrScore(Integer hrScore) { this.hrScore = hrScore; }
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    public String getCodingPrompt() { return codingPrompt; }
    public void setCodingPrompt(String codingPrompt) { this.codingPrompt = codingPrompt; }
    public String getCodingLanguage() { return codingLanguage; }
    public void setCodingLanguage(String codingLanguage) { this.codingLanguage = codingLanguage; }
    public String getCodingFeedback() { return codingFeedback; }
    public void setCodingFeedback(String codingFeedback) { this.codingFeedback = codingFeedback; }
    public String getTechnicalTranscript() { return technicalTranscript; }
    public void setTechnicalTranscript(String technicalTranscript) { this.technicalTranscript = technicalTranscript; }
    public String getTechnicalFeedback() { return technicalFeedback; }
    public void setTechnicalFeedback(String technicalFeedback) { this.technicalFeedback = technicalFeedback; }
    public String getHrTranscript() { return hrTranscript; }
    public void setHrTranscript(String hrTranscript) { this.hrTranscript = hrTranscript; }
    public String getHrFeedback() { return hrFeedback; }
    public void setHrFeedback(String hrFeedback) { this.hrFeedback = hrFeedback; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
