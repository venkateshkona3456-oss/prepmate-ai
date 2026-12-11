package com.prepmate.repository;

import com.prepmate.model.StudentTargetCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTargetCompanyRepository extends JpaRepository<StudentTargetCompany, Long> {
    List<StudentTargetCompany> findByStudentId(Long studentId);
    Optional<StudentTargetCompany> findByStudentIdAndCompanyId(Long studentId, Long companyId);
    void deleteByCompanyId(Long companyId);
}
