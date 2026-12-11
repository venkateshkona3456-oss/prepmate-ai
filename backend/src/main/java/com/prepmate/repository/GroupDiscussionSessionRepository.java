package com.prepmate.repository;

import com.prepmate.model.GroupDiscussionSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GroupDiscussionSessionRepository extends JpaRepository<GroupDiscussionSession, Long> {
    List<GroupDiscussionSession> findByUserIdOrderByCreatedAtDesc(Long userId);
}
