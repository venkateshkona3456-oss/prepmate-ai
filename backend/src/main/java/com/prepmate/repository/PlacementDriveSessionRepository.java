package com.prepmate.repository;

import com.prepmate.model.PlacementDriveSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlacementDriveSessionRepository extends JpaRepository<PlacementDriveSession, Long> {
    List<PlacementDriveSession> findByUserIdOrderByCreatedAtDesc(Long userId);
}
