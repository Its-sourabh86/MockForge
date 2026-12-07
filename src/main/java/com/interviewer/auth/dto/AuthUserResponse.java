package com.interviewer.auth.dto;

import com.interviewer.user.entity.UserEntity;
import java.time.Instant;
import java.util.UUID;

public record AuthUserResponse(
        UUID id,
        String username,
        String email,
        String name,
        String givenName,
        String preferredName,
        String pictureUrl,
        boolean phoneVerified,
        boolean signedUp,
        String rank,
        int points,
        boolean atRisk,
        int credits,
        String freeStatus,
        Instant unlimitedUntil,
        boolean admin
) {
    public static AuthUserResponse from(UserEntity user) {
        return new AuthUserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getName(),
                user.getGivenName(),
                user.getPreferredName(),
                user.getPictureUrl(),
                user.isPhoneVerified(),
                user.isSignedUp(),
                user.getRankName(),
                user.getPoints(),
                user.isAtRisk(),
                user.getCredits(),
                user.getFreeStatus(),
                user.getUnlimitedUntil(),
                user.isAdmin()
        );
    }
}
