package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "adaptive_aptitude_sessions")
public class AdaptiveAptitudeSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "focus_category", nullable = false, length = 30)
    private String focusCategory = "ALL";

    @Column(name = "current_difficulty", nullable = false, length = 20)
    private String currentDifficulty = "MEDIUM";

    @Column(name = "target_questions", nullable = false)
    private Integer targetQuestions = 5;

    @Column(name = "answered_count", nullable = false)
    private Integer answeredCount = 0;

    @Column(name = "correct_count", nullable = false)
    private Integer correctCount = 0;

    @Column(name = "score_percent")
    private Double scorePercent = 0.0;

    @Column(nullable = false, length = 20)
    private String status = "IN_PROGRESS";

    @Column(name = "asked_question_ids", columnDefinition = "TEXT")
    private String askedQuestionIds = "";

    @Column(name = "current_question_id")
    private Long currentQuestionId;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFocusCategory() { return focusCategory; }
    public void setFocusCategory(String focusCategory) { this.focusCategory = focusCategory; }
    public String getCurrentDifficulty() { return currentDifficulty; }
    public void setCurrentDifficulty(String currentDifficulty) { this.currentDifficulty = currentDifficulty; }
    public Integer getTargetQuestions() { return targetQuestions; }
    public void setTargetQuestions(Integer targetQuestions) { this.targetQuestions = targetQuestions; }
    public Integer getAnsweredCount() { return answeredCount; }
    public void setAnsweredCount(Integer answeredCount) { this.answeredCount = answeredCount; }
    public Integer getCorrectCount() { return correctCount; }
    public void setCorrectCount(Integer correctCount) { this.correctCount = correctCount; }
    public Double getScorePercent() { return scorePercent; }
    public void setScorePercent(Double scorePercent) { this.scorePercent = scorePercent; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAskedQuestionIds() { return askedQuestionIds; }
    public void setAskedQuestionIds(String askedQuestionIds) { this.askedQuestionIds = askedQuestionIds; }
    public Long getCurrentQuestionId() { return currentQuestionId; }
    public void setCurrentQuestionId(Long currentQuestionId) { this.currentQuestionId = currentQuestionId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
