package com.interviewer.resume.repository;

import com.interviewer.resume.entity.ResumeEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<ResumeEntity, UUID> {
    Optional<ResumeEntity> findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(UUID userId);
}
