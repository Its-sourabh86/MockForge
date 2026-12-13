package com.interviewer.judge.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code POST /api/run-tests}.
 */
public record RunTestsRequest(
        String problemSlug,

        @NotBlank(message = "Language is required (java, python, cpp, javascript)")
        String language,

        @NotBlank(message = "Code must not be empty")
        String code,

        String mode,

        String customStdin) {
}
