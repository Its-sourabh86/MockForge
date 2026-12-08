package com.interviewer.resume.repository;

import com.interviewer.resume.entity.ResumeEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResumeRepository extends JpaRepository<ResumeEntity, UUID> {
    Optional<ResumeEntity> findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(UUID userId);

    @Modifying
    @Query("UPDATE ResumeEntity r SET r.active = false WHERE r.userId = :userId AND r.active = true")
    int deactivateAllForUser(@Param("userId") UUID userId);
}
