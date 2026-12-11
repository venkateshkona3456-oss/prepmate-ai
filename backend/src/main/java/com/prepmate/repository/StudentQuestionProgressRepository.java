package com.prepmate.repository;

import com.prepmate.model.StudentQuestionProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentQuestionProgressRepository extends JpaRepository<StudentQuestionProgress, Long> {
    List<StudentQuestionProgress> findByStudentId(Long studentId);
    List<StudentQuestionProgress> findByStudentIdAndCompanyId(Long studentId, Long companyId);
    Optional<StudentQuestionProgress> findByStudentIdAndQuestionId(Long studentId, Long questionId);
    long countByStudentIdAndPracticedTrue(Long studentId);
    long countByStudentIdAndCompanyIdAndPracticedTrue(Long studentId, Long companyId);
    void deleteByQuestionId(Long questionId);
    void deleteByCompanyId(Long companyId);
}
