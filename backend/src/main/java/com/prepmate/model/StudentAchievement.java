package com.prepmate.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "student_achievements",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "badge_code"})
)
public class StudentAchievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "badge_code", nullable = false, length = 60)
    private String badgeCode;

    @Column(name = "badge_title", nullable = false, length = 100)
    private String badgeTitle;

    @Column(length = 255)
    private String description;

    @Column(name = "points_bonus")
    private Integer pointsBonus = 25;

    @Column(name = "earned_at", updatable = false)
    private Instant earnedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getBadgeCode() { return badgeCode; }
    public void setBadgeCode(String badgeCode) { this.badgeCode = badgeCode; }
    public String getBadgeTitle() { return badgeTitle; }
    public void setBadgeTitle(String badgeTitle) { this.badgeTitle = badgeTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getPointsBonus() { return pointsBonus; }
    public void setPointsBonus(Integer pointsBonus) { this.pointsBonus = pointsBonus; }
    public Instant getEarnedAt() { return earnedAt; }
}
