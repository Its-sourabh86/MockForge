package com.interviewer.user.controller;

import com.interviewer.common.response.ApiResponse;
import com.interviewer.security.SecurityUser;
import com.interviewer.user.dto.ProfileResponse;
import com.interviewer.user.dto.UpdateProfileRequest;
import com.interviewer.user.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserProfileService userProfileService;

    public ProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile(
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(userProfileService.getProfile(currentUser.getId())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        ProfileResponse updated = userProfileService.updateProfile(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok(updated, "Profile updated"));
    }
}
