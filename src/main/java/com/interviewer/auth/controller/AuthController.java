package com.interviewer.auth.controller;

import com.interviewer.auth.dto.AuthConfigResponse;
import com.interviewer.auth.dto.AuthUserResponse;
import com.interviewer.auth.dto.LoginRequest;
import com.interviewer.auth.dto.RegisterRequest;
import com.interviewer.auth.service.AuthService;
import com.interviewer.common.response.ApiResponse;
import com.interviewer.security.SecurityUser;
import com.interviewer.user.entity.UserEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<AuthConfigResponse>> config() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getConfig()));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthUserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserEntity user = authService.register(request);
        ResponseCookie cookie = authService.buildAuthCookie(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok(AuthUserResponse.from(user), "Account created"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthUserResponse>> login(@Valid @RequestBody LoginRequest request) {
        UserEntity user = authService.login(request);
        ResponseCookie cookie = authService.buildAuthCookie(user);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok(AuthUserResponse.from(user), "Signed in"));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthUserResponse>> me(@AuthenticationPrincipal SecurityUser currentUser) {
        UserEntity fresh = authService.getById(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(AuthUserResponse.from(fresh)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        ResponseCookie cleared = authService.buildLogoutCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .body(ApiResponse.ok(null, "Signed out"));
    }

    @PostMapping("/signed-up")
    public ResponseEntity<ApiResponse<AuthUserResponse>> markSignedUp(
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        UserEntity updated = authService.markSignedUp(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(AuthUserResponse.from(updated), "Onboarding completed"));
    }
}
