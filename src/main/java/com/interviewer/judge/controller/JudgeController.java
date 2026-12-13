package com.interviewer.judge.controller;

import com.interviewer.common.response.ApiResponse;
import com.interviewer.judge.dto.RunTestsRequest;
import com.interviewer.judge.dto.RunTestsResponse;
import com.interviewer.judge.service.JudgeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class JudgeController {

    private final JudgeService judgeService;

    public JudgeController(JudgeService judgeService) {
        this.judgeService = judgeService;
    }

    @PostMapping("/run-tests")
    public ResponseEntity<ApiResponse<RunTestsResponse>> runTests(
            @Valid @RequestBody RunTestsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(judgeService.runTests(request)));
    }
}
