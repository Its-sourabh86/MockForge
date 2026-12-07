package com.interviewer.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Pattern(
                regexp = "^[a-zA-Z0-9_]{3,24}$",
                message = "Username must be 3-24 characters using letters, numbers, or underscore"
        )
        String username,

        @Size(max = 60, message = "Preferred name must be at most 60 characters")
        String preferredName,

        @Size(max = 120, message = "College name must be at most 120 characters")
        String college,

        @Min(value = 1980, message = "Graduation year must be >= 1980")
        @Max(value = 2040, message = "Graduation year must be <= 2040")
        Integer graduationYear,

        @Size(max = 80, message = "Target role must be at most 80 characters")
        String targetRole,

        @Size(max = 500, message = "LinkedIn URL is too long")
        @Pattern(regexp = "^$|^https?://.*", message = "LinkedIn URL must start with http:// or https://")
        String linkedinUrl,

        @Size(max = 500, message = "GitHub URL is too long")
        @Pattern(regexp = "^$|^https?://.*", message = "GitHub URL must start with http:// or https://")
        String githubUrl,

        Boolean showOnLeaderboard
) {
}
