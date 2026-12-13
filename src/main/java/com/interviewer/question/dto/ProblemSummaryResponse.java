package com.interviewer.question.dto;

import java.util.List;
import java.util.UUID;

/**
 * Lightweight problem summary for catalog listing and Setup Wizard filtering.
 */
public record ProblemSummaryResponse(
        UUID id,
        String slug,
        String title,
        String roundType,
        String difficulty,
        List<String> companies,
        List<String> topics) {
}
