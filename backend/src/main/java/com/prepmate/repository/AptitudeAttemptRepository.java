package com.prepmate.repository;

import com.prepmate.model.AptitudeAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AptitudeAttemptRepository extends JpaRepository<AptitudeAttempt, Long> {
    List<AptitudeAttempt> findByUserIdOrderByAttemptedAtDesc(Long userId);
}
