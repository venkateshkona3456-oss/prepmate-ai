package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "student_target_companies",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "company_id"})
)
public class StudentTargetCompany {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Instant getCreatedAt() { return createdAt; }
}
