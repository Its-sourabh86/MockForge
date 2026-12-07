package com.interviewer.evaluation.repository;

import com.interviewer.evaluation.entity.SessionReportEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionReportRepository extends JpaRepository<SessionReportEntity, UUID> {
}
