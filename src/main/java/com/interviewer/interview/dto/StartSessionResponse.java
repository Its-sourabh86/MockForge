package com.interviewer.interview.dto;

import com.interviewer.question.dto.ProblemDetailResponse;
import java.util.UUID;

/**
 * Response returned by {@code POST /api/session/start} containing the LiveKit room credentials.
 */
public record StartSessionResponse(
        UUID sessionId,
        String roomName,
        String livekitUrl,
        String token,
        String roundType,
        String interviewerKey,
        String difficulty,
        String language,
        ProblemDetailResponse problem) {
}
