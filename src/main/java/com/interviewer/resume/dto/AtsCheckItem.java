package com.interviewer.resume.dto;

/**
 * Single check item within the 10-check ATS evaluation report.
 */
public record AtsCheckItem(
        String key,
        String label,
        boolean passed,
        int score,
        String feedback) {
}
