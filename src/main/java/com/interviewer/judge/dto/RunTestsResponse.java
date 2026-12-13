package com.interviewer.judge.dto;

import java.util.List;

/**
 * Aggregated result returned by {@code POST /api/run-tests}.
 */
public record RunTestsResponse(
        String mode,
        String language,
        String overallStatus,
        int passedCount,
        int totalCount,
        Integer maxRuntimeMs,
        Integer maxMemoryKb,
        List<TestCaseResult> results) {
}
