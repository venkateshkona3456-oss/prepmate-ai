package com.prepmate.repository;

import com.prepmate.model.AdminTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdminTaskRepository extends JpaRepository<AdminTask, Long> {
    List<AdminTask> findByActiveTrueOrderByCreatedAtDesc();
    List<AdminTask> findByCompanyIdIsNullAndActiveTrueOrderByCreatedAtDesc();
    List<AdminTask> findByCompanyIdAndActiveTrueOrderByCreatedAtDesc(Long companyId);
    List<AdminTask> findByCompanyIdOrderByCreatedAtDesc(Long companyId);
    List<AdminTask> findAllByOrderByCreatedAtDesc();
    void deleteByCompanyId(Long companyId);
}
