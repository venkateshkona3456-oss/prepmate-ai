package com.prepmate.repository;

import com.prepmate.model.StudentSavedQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentSavedQuestionRepository extends JpaRepository<StudentSavedQuestion, Long> {
    List<StudentSavedQuestion> findByStudentIdOrderBySavedAtDesc(Long studentId);
    Optional<StudentSavedQuestion> findByStudentIdAndQuestionId(Long studentId, Long questionId);
    void deleteByQuestionId(Long questionId);
}
