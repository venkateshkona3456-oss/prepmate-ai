package com.prepmate.repository;

import com.prepmate.model.PlacementNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlacementNotificationRepository extends JpaRepository<PlacementNotification, Long> {
    List<PlacementNotification> findByActiveTrueOrderByPublishedAtDesc();
    List<PlacementNotification> findAllByOrderByPublishedAtDesc();
}
