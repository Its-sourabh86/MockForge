package com.interviewer.resume.dto;

import com.interviewer.resume.entity.ResumeEntity;
import java.time.Instant;
import java.util.UUID;

/**
 * Public API representation of a user's uploaded resume.
 */
public record ResumeResponse(
        UUID id,
        String filename,
        String contentType,
        String storageKey,
        boolean experienced,
        Integer atsScore,
        int extractedTextLength,
        String extractedTextPreview,
        Instant createdAt) {

    private static final int PREVIEW_LIMIT = 400;

    public static ResumeResponse from(ResumeEntity entity) {
        String text = entity.getExtractedText() == null ? "" : entity.getExtractedText();
        String preview = text.length() <= PREVIEW_LIMIT
                ? text
                : text.substring(0, PREVIEW_LIMIT) + "...";

        return new ResumeResponse(
                entity.getId(),
                entity.getFilename(),
                entity.getContentType(),
                entity.getStorageKey(),
                entity.isExperienced(),
                entity.getAtsScore(),
                text.length(),
                preview,
                entity.getCreatedAt());
    }
}
