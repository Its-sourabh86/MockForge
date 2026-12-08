package com.interviewer.resume.dto;

import java.util.List;
import java.util.UUID;

/**
 * Complete 10-check ATS evaluation report returned for an active resume.
 */
public record AtsReportResponse(
        UUID resumeId,
        int score,
        List<AtsCheckItem> checks,
        List<String> suggestions,
        boolean aiPowered) {
}
