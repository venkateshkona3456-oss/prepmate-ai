package com.prepmate.repository;

import com.prepmate.model.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {
    List<DailyTask> findByUserIdOrderByCreatedAtDesc(Long userId);
}
