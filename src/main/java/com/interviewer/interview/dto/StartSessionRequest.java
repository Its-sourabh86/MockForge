package com.interviewer.interview.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code POST /api/session/start}.
 */
public record StartSessionRequest(
        @NotBlank(message = "roundType is required")
        String roundType,

        @NotBlank(message = "interviewerKey is required")
        String interviewerKey,

        String difficulty,
        String language,
        String companyTag,
        String topicTag,
        String problemSlug,
        String jdText) {
}
