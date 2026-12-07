package com.interviewer.interview.repository;

import com.interviewer.interview.entity.InterviewSessionEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewSessionRepository extends JpaRepository<InterviewSessionEntity, UUID> {
    List<InterviewSessionEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
