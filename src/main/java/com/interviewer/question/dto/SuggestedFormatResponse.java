package com.interviewer.question.dto;

/**
 * Personalized interview format recommendation based on the user's profile and resume.
 */
public record SuggestedFormatResponse(
        String roundType,
        String difficulty,
        String interviewerKey,
        String suggestedLanguage,
        String reason) {
}
