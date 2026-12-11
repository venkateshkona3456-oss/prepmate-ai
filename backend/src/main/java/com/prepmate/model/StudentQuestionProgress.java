package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "student_question_progress",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "question_id"})
)
public class StudentQuestionProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    private Boolean practiced = true;

    @Column(name = "practiced_at")
    private Instant practicedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Boolean getPracticed() { return practiced; }
    public void setPracticed(Boolean practiced) { this.practiced = practiced; }
    public Instant getPracticedAt() { return practicedAt; }
    public void setPracticedAt(Instant practicedAt) { this.practicedAt = practicedAt; }
}
