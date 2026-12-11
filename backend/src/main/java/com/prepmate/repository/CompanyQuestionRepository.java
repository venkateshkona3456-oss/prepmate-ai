package com.prepmate.repository;

import com.prepmate.model.CompanyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CompanyQuestionRepository extends JpaRepository<CompanyQuestion, Long> {
    List<CompanyQuestion> findByCompanyIdOrderByIdDesc(Long companyId);
    List<CompanyQuestion> findByCompanyIdAndQuestionTypeOrderByIdDesc(Long companyId, String questionType);
    long countByCompanyId(Long companyId);
    void deleteByCompanyId(Long companyId);

    @Query("SELECT DISTINCT q.companyId FROM CompanyQuestion q")
    List<Long> findDistinctCompanyIds();
}
