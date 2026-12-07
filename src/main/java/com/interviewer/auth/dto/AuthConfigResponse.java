package com.interviewer.auth.dto;

public record AuthConfigResponse(
        boolean googleEnabled,
        boolean githubEnabled,
        boolean linkedinEnabled
) {
}
