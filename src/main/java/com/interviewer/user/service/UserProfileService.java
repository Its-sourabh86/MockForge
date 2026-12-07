package com.interviewer.user.service;

import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.resume.entity.ResumeEntity;
import com.interviewer.resume.repository.ResumeRepository;
import com.interviewer.user.dto.ProfileResponse;
import com.interviewer.user.dto.UpdateProfileRequest;
import com.interviewer.user.entity.UserEntity;
import com.interviewer.user.repository.UserRepository;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    private static final Logger log = LoggerFactory.getLogger(UserProfileService.class);

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;

    public UserProfileService(UserRepository userRepository, ResumeRepository resumeRepository) {
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ResumeEntity activeResume = resumeRepository
                .findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                .orElse(null);
        return ProfileResponse.from(user, activeResume);
    }

    @Transactional
    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest req) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (req.username() != null && !req.username().isBlank()) {
            String nextUsername = req.username().trim();
            if (!nextUsername.equalsIgnoreCase(user.getUsername())
                    && userRepository.existsByUsernameIgnoreCase(nextUsername)) {
                throw new BadRequestException("This username is already taken. Please choose another.");
            }
            user.setUsername(nextUsername);
        }
        if (req.preferredName() != null) {
            user.setPreferredName(emptyToNull(req.preferredName()));
        }
        if (req.college() != null) {
            user.setCollege(emptyToNull(req.college()));
        }
        if (req.graduationYear() != null) {
            user.setGraduationYear(req.graduationYear());
        }
        if (req.targetRole() != null) {
            user.setTargetRole(emptyToNull(req.targetRole()));
        }
        if (req.linkedinUrl() != null) {
            user.setLinkedinUrl(emptyToNull(req.linkedinUrl()));
        }
        if (req.githubUrl() != null) {
            user.setGithubUrl(emptyToNull(req.githubUrl()));
        }
        if (req.showOnLeaderboard() != null) {
            user.setShowOnLeaderboard(req.showOnLeaderboard());
        }

        user.setUpdatedAt(Instant.now());
        UserEntity saved = userRepository.save(user);
        log.info("Profile updated: userId={}, username={}", saved.getId(), saved.getUsername());

        ResumeEntity activeResume = resumeRepository
                .findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                .orElse(null);
        return ProfileResponse.from(saved, activeResume);
    }

    private static String emptyToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
