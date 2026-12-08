package com.interviewer.resume.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.resume.dto.AtsCheckItem;
import com.interviewer.resume.dto.AtsReportResponse;
import com.interviewer.resume.dto.ResumeResponse;
import com.interviewer.resume.entity.ResumeEntity;
import com.interviewer.resume.repository.ResumeRepository;
import com.interviewer.resume.service.GeminiAtsClient.AtsEvaluation;
import com.interviewer.user.entity.UserEntity;
import com.interviewer.user.repository.UserRepository;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Coordinates resume validation, text extraction, object storage upload, ATS scoring, and DB persistence.
 */
@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ResumeTextExtractor textExtractor;
    private final S3StorageService storageService;
    private final GeminiAtsClient atsClient;
    private final ObjectMapper objectMapper;

    public ResumeService(
            ResumeRepository resumeRepository,
            UserRepository userRepository,
            ResumeTextExtractor textExtractor,
            S3StorageService storageService,
            GeminiAtsClient atsClient,
            ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.textExtractor = textExtractor;
        this.storageService = storageService;
        this.atsClient = atsClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ResumeResponse uploadResume(UUID userId, MultipartFile file, boolean experienced) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Resume file is required");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Could not read uploaded resume file");
        }

        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();

        // 1. Validate size/type and extract plain text before touching object storage.
        String extractedText = textExtractor.extract(originalFilename, contentType, bytes);

        // 2. Upload original file to S3/MinIO/R2.
        String storageKey = storageService.uploadResume(userId, originalFilename, contentType, bytes);

        // 3. Persist metadata & extracted text; clean up S3 object if DB save fails.
        try {
            resumeRepository.deactivateAllForUser(userId);

            ResumeEntity entity = new ResumeEntity();
            entity.setUserId(userId);
            entity.setFilename(originalFilename != null ? originalFilename : "resume.pdf");
            entity.setContentType(contentType);
            entity.setStorageKey(storageKey);
            entity.setExtractedText(extractedText);
            entity.setExperienced(experienced);
            entity.setActive(true);

            ResumeEntity saved = resumeRepository.save(entity);
            return ResumeResponse.from(saved);
        } catch (RuntimeException ex) {
            storageService.deleteQuietly(storageKey);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public ResumeResponse getActiveResume(UUID userId) {
        ResumeEntity entity = requireActiveResume(userId);
        return ResumeResponse.from(entity);
    }

    @Transactional
    public AtsReportResponse analyzeAts(UUID userId) {
        ResumeEntity entity = requireActiveResume(userId);
        String targetRole = userRepository.findById(userId)
                .map(UserEntity::getTargetRole)
                .orElse(null);

        AtsEvaluation evaluation = atsClient.evaluate(
                entity.getExtractedText(),
                entity.isExperienced(),
                targetRole);

        entity.setAtsScore(evaluation.score());
        entity.setAtsChecksJson(toJson(evaluation.checks()));
        entity.setAtsSuggestionsJson(toJson(evaluation.suggestions()));
        resumeRepository.save(entity);

        return new AtsReportResponse(
                entity.getId(),
                evaluation.score(),
                evaluation.checks(),
                evaluation.suggestions(),
                evaluation.aiPowered());
    }

    @Transactional
    public AtsReportResponse getAtsReport(UUID userId) {
        ResumeEntity entity = requireActiveResume(userId);
        if (entity.getAtsScore() == null || entity.getAtsChecksJson() == null) {
            return analyzeAts(userId);
        }

        List<AtsCheckItem> checks = fromJson(entity.getAtsChecksJson(), new TypeReference<>() {});
        List<String> suggestions = entity.getAtsSuggestionsJson() == null
                ? List.of()
                : fromJson(entity.getAtsSuggestionsJson(), new TypeReference<>() {});

        return new AtsReportResponse(
                entity.getId(),
                entity.getAtsScore(),
                checks,
                suggestions,
                true);
    }

    private ResumeEntity requireActiveResume(UUID userId) {
        return resumeRepository.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No active resume found"));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to serialize ATS report", ex);
        }
    }

    private <T> T fromJson(String json, TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to deserialize ATS report", ex);
        }
    }
}
