package com.interviewer.user.dto;

import com.interviewer.resume.entity.ResumeEntity;
import com.interviewer.user.entity.UserEntity;
import java.time.Instant;
import java.util.UUID;

public record ProfileResponse(
        UUID id,
        String username,
        String email,
        String preferredName,
        String college,
        Integer graduationYear,
        String targetRole,
        String linkedinUrl,
        String githubUrl,
        boolean showOnLeaderboard,
        String phone,
        boolean phoneVerified,
        ResumeSummary resume
) {
    public record ResumeSummary(
            UUID id,
            String filename,
            boolean experienced,
            Integer atsScore,
            Instant uploadedAt
    ) {
        public static ResumeSummary from(ResumeEntity entity) {
            return new ResumeSummary(
                    entity.getId(),
                    entity.getFilename(),
                    entity.isExperienced(),
                    entity.getAtsScore(),
                    entity.getCreatedAt()
            );
        }
    }

    public static ProfileResponse from(UserEntity user, ResumeEntity activeResume) {
        return new ProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPreferredName(),
                user.getCollege(),
                user.getGraduationYear(),
                user.getTargetRole(),
                user.getLinkedinUrl(),
                user.getGithubUrl(),
                user.isShowOnLeaderboard(),
                user.getPhone(),
                user.isPhoneVerified(),
                activeResume != null ? ResumeSummary.from(activeResume) : null
        );
    }
}
