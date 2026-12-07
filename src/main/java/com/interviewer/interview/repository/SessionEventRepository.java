package com.interviewer.interview.repository;

import com.interviewer.interview.entity.SessionEventEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionEventRepository extends JpaRepository<SessionEventEntity, Long> {
    List<SessionEventEntity> findBySessionIdOrderByTimestampSAsc(UUID sessionId);
}
