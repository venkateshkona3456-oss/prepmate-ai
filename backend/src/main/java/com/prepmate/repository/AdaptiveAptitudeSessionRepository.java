package com.prepmate.repository;

import com.prepmate.model.AdaptiveAptitudeSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdaptiveAptitudeSessionRepository extends JpaRepository<AdaptiveAptitudeSession, Long> {
    List<AdaptiveAptitudeSession> findByUserIdOrderByCreatedAtDesc(Long userId);
}
