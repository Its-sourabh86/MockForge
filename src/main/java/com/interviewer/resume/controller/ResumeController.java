package com.interviewer.resume.controller;

import com.interviewer.common.response.ApiResponse;
import com.interviewer.resume.dto.AtsReportResponse;
import com.interviewer.resume.dto.ResumeResponse;
import com.interviewer.resume.service.ResumeService;
import com.interviewer.security.SecurityUser;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile/resume")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ResumeResponse>> uploadResume(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestPart("file") MultipartFile file,
            @RequestParam(name = "experienced", defaultValue = "false") boolean experienced) {
        ResumeResponse response = resumeService.uploadResume(currentUser.getId(), file, experienced);
        return ResponseEntity.ok(ApiResponse.ok(response, "Resume uploaded and parsed"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ResumeResponse>> getActiveResume(
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(resumeService.getActiveResume(currentUser.getId())));
    }

    @PostMapping("/ats")
    public ResponseEntity<ApiResponse<AtsReportResponse>> analyzeAts(
            @AuthenticationPrincipal SecurityUser currentUser) {
        AtsReportResponse report = resumeService.analyzeAts(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(report, "ATS analysis completed"));
    }

    @GetMapping("/ats")
    public ResponseEntity<ApiResponse<AtsReportResponse>> getAtsReport(
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(resumeService.getAtsReport(currentUser.getId())));
    }
}
