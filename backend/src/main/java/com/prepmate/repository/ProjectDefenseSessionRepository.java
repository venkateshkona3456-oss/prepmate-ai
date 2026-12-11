package com.prepmate.repository;

import com.prepmate.model.ProjectDefenseSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjectDefenseSessionRepository extends JpaRepository<ProjectDefenseSession, Long> {
    List<ProjectDefenseSession> findByUserIdOrderByCreatedAtDesc(Long userId);
}
