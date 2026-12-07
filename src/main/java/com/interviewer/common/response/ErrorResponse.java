package com.interviewer.common.response;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        boolean success,
        String code,
        String detail,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
    public static ErrorResponse of(String code, String detail) {
        return new ErrorResponse(false, code, detail, null, Instant.now());
    }

    public static ErrorResponse validation(String detail, Map<String, String> fieldErrors) {
        return new ErrorResponse(false, "VALIDATION_ERROR", detail, fieldErrors, Instant.now());
    }
}
