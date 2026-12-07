package com.interviewer.auth.controller;

import com.interviewer.auth.dto.AuthUserResponse;
import com.interviewer.auth.dto.PhoneStartRequest;
import com.interviewer.auth.dto.PhoneVerifyRequest;
import com.interviewer.auth.service.PhoneOtpService;
import com.interviewer.common.response.ApiResponse;
import com.interviewer.security.SecurityUser;
import com.interviewer.user.entity.UserEntity;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/phone")
public class PhoneAuthController {

    private final PhoneOtpService phoneOtpService;

    public PhoneAuthController(PhoneOtpService phoneOtpService) {
        this.phoneOtpService = phoneOtpService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<Map<String, Object>>> start(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody PhoneStartRequest request
    ) {
        String normalizedPhone = phoneOtpService.startVerification(currentUser.getId(), request.phone());
        return ResponseEntity.ok(ApiResponse.ok(
                Map.of("phone", normalizedPhone, "expiresInSeconds", 300),
                "OTP sent"
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<AuthUserResponse>> verify(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody PhoneVerifyRequest request
    ) {
        UserEntity updated = phoneOtpService.verifyOtp(
                currentUser.getId(),
                request.phone(),
                request.code()
        );
        return ResponseEntity.ok(ApiResponse.ok(AuthUserResponse.from(updated), "Phone verified"));
    }
}
