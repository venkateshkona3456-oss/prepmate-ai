package com.prepmate.repository;

import com.prepmate.model.CompanyPrepModule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompanyPrepModuleRepository extends JpaRepository<CompanyPrepModule, Long> {
    List<CompanyPrepModule> findByCompanyName(String companyName);
    List<CompanyPrepModule> findByCategoryOrderByCompanyNameAsc(String category);
    boolean existsByCompanyNameIgnoreCase(String companyName);
    long countByCategory(String category);
}
