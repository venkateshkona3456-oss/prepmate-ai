package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "company_questions")
public class CompanyQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "question_type", nullable = false, length = 30)
    private String questionType = "TECHNICAL"; // PREVIOUS_INTERVIEW | TECHNICAL | CODING | APTITUDE | HR

    @Column(length = 20)
    private String difficulty = "MEDIUM";

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "answer_text", nullable = false, columnDefinition = "TEXT")
    private String answerText;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "java_solution", columnDefinition = "TEXT")
    private String javaSolution;

    @Column(name = "python_solution", columnDefinition = "TEXT")
    private String pythonSolution;

    @Column(name = "sql_solution", columnDefinition = "TEXT")
    private String sqlSolution;

    @Column(name = "interview_date")
    private LocalDate interviewDate;

    @Column(name = "source_type", length = 30)
    private String sourceType = "STUDY_PRACTICE"; // VERIFIED | COMMUNITY_REPORTED | ADMIN_ADDED | STUDY_PRACTICE

    @Column(name = "source_label", length = 180)
    private String sourceLabel = "PrepMate Study Practice Bank";

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getAnswerText() { return answerText; }
    public void setAnswerText(String answerText) { this.answerText = answerText; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public String getJavaSolution() { return javaSolution; }
    public void setJavaSolution(String javaSolution) { this.javaSolution = javaSolution; }
    public String getPythonSolution() { return pythonSolution; }
    public void setPythonSolution(String pythonSolution) { this.pythonSolution = pythonSolution; }
    public String getSqlSolution() { return sqlSolution; }
    public void setSqlSolution(String sqlSolution) { this.sqlSolution = sqlSolution; }
    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }
    public Instant getCreatedAt() { return createdAt; }
}
