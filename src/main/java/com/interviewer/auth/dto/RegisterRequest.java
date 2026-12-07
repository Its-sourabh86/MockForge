package com.interviewer.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Pattern(
                regexp = "^[a-zA-Z0-9_]{3,24}$",
                message = "Username must be 3-24 characters using letters, numbers, or underscore"
        )
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String password,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword
) {
    @AssertTrue(message = "Password and confirm password do not match")
    public boolean isPasswordsMatch() {
        return password == null || password.equals(confirmPassword);
    }
}
