package com.prepmate.repository;

import com.prepmate.model.StudentTaskCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTaskCompletionRepository extends JpaRepository<StudentTaskCompletion, Long> {
    List<StudentTaskCompletion> findByStudentId(Long studentId);
    Optional<StudentTaskCompletion> findByStudentIdAndAdminTaskId(Long studentId, Long adminTaskId);
    long countByStudentIdAndCompletedTrue(Long studentId);
    long countByAdminTaskIdAndCompletedTrue(Long adminTaskId);
    void deleteByAdminTaskId(Long adminTaskId);
}
