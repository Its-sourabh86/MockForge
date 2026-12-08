package com.interviewer.resume.service;

import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.resume.dto.ResumeResponse;
import com.interviewer.resume.entity.ResumeEntity;
import com.interviewer.resume.repository.ResumeRepository;
import java.io.IOException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Coordinates resume validation, text extraction, object storage upload, and DB persistence.
 */
@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeTextExtractor textExtractor;
    private final S3StorageService storageService;

    public ResumeService(
            ResumeRepository resumeRepository,
            ResumeTextExtractor textExtractor,
            S3StorageService storageService) {
        this.resumeRepository = resumeRepository;
        this.textExtractor = textExtractor;
        this.storageService = storageService;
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
        ResumeEntity entity = resumeRepository.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No active resume found"));
        return ResumeResponse.from(entity);
    }
}
