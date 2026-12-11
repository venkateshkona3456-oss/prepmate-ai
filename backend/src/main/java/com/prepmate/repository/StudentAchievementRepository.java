package com.prepmate.repository;

import com.prepmate.model.StudentAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentAchievementRepository extends JpaRepository<StudentAchievement, Long> {
    List<StudentAchievement> findByStudentIdOrderByEarnedAtDesc(Long studentId);
    boolean existsByStudentIdAndBadgeCode(Long studentId, String badgeCode);
}
