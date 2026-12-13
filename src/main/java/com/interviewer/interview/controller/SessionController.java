package com.interviewer.interview.controller;

import com.interviewer.common.response.ApiResponse;
import com.interviewer.interview.dto.StartSessionRequest;
import com.interviewer.interview.dto.StartSessionResponse;
import com.interviewer.interview.service.InterviewSessionService;
import com.interviewer.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/session")
public class SessionController {

    private final InterviewSessionService sessionService;

    public SessionController(InterviewSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<StartSessionResponse>> startSession(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody StartSessionRequest request) {
        StartSessionResponse response = sessionService.startSession(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Interview session started"));
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<ApiResponse<Void>> endSession(
            @AuthenticationPrincipal SecurityUser currentUser,
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("endReason") : null;
        sessionService.endSession(currentUser.getId(), id, reason);
        return ResponseEntity.ok(ApiResponse.ok(null, "Interview session ended"));
    }
}
