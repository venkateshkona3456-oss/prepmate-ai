package com.prepmate.repository;

import com.prepmate.model.StudentCompanyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentCompanyTaskRepository extends JpaRepository<StudentCompanyTask, Long> {
    List<StudentCompanyTask> findByStudentIdAndCompanyIdOrderByCreatedAtDesc(Long studentId, Long companyId);
    List<StudentCompanyTask> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    void deleteByCompanyId(Long companyId);
}
