package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "student_task_completions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "admin_task_id"})
)
public class StudentTaskCompletion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "admin_task_id", nullable = false)
    private Long adminTaskId;

    private Boolean completed = true;

    @Column(name = "completed_date")
    private LocalDate completedDate = LocalDate.now();

    @Column(name = "completed_at")
    private Instant completedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getAdminTaskId() { return adminTaskId; }
    public void setAdminTaskId(Long adminTaskId) { this.adminTaskId = adminTaskId; }
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    public LocalDate getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDate completedDate) { this.completedDate = completedDate; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
