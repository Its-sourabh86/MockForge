package com.interviewer.question.controller;

import com.interviewer.common.response.ApiResponse;
import com.interviewer.question.dto.CompanyCatalogResponse;
import com.interviewer.question.dto.ProblemDetailResponse;
import com.interviewer.question.dto.ProblemSummaryResponse;
import com.interviewer.question.dto.SuggestedFormatResponse;
import com.interviewer.question.service.CatalogService;
import com.interviewer.security.SecurityUser;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/problems")
    public ResponseEntity<ApiResponse<List<ProblemSummaryResponse>>> listProblems(
            @RequestParam(required = false) String roundType,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String topic) {
        return ResponseEntity.ok(ApiResponse.ok(
                catalogService.listProblems(roundType, difficulty, company, topic)));
    }

    @GetMapping("/problems/{slug}")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> getProblem(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getProblemBySlug(slug)));
    }

    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<CompanyCatalogResponse>> getCompanies() {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getCompanyCatalog()));
    }

    @GetMapping("/suggested-format")
    public ResponseEntity<ApiResponse<SuggestedFormatResponse>> getSuggestedFormat(
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.suggestFormat(currentUser.getId())));
    }
}
