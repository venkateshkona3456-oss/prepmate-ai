package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "student_saved_questions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "question_id"})
)
public class StudentSavedQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "saved_at", updatable = false)
    private Instant savedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public Instant getSavedAt() { return savedAt; }
}
