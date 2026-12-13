package com.interviewer.question.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Full problem details for the IDE/CallRoom. Intentionally omits hidden test cases.
 */
public record ProblemDetailResponse(
        UUID id,
        String slug,
        String title,
        String roundType,
        String difficulty,
        List<String> companies,
        List<String> topics,
        String statement,
        List<Map<String, Object>> examples,
        List<String> constraints,
        Map<String, String> starterCode,
        List<Map<String, Object>> sampleTests) {
}
