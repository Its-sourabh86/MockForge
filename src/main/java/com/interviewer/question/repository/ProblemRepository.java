package com.interviewer.question.repository;

import com.interviewer.question.entity.ProblemEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<ProblemEntity, UUID> {
    Optional<ProblemEntity> findBySlug(String slug);
    List<ProblemEntity> findByRoundTypeAndDifficulty(String roundType, String difficulty);
}
