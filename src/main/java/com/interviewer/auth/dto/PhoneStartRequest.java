package com.interviewer.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record PhoneStartRequest(
        @NotBlank(message = "Phone number is required")
        String phone
) {
}
