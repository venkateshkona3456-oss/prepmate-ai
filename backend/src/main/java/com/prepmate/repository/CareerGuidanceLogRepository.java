package com.prepmate.repository;

import com.prepmate.model.CareerGuidanceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CareerGuidanceLogRepository extends JpaRepository<CareerGuidanceLog, Long> {
    List<CareerGuidanceLog> findByUserIdOrderByCreatedAtAsc(Long userId);
}
