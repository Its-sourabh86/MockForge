package com.interviewer.auth.repository;

import com.interviewer.auth.entity.AuthIdentityEntity;
import com.interviewer.common.enums.AuthProvider;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthIdentityRepository extends JpaRepository<AuthIdentityEntity, UUID> {
    Optional<AuthIdentityEntity> findByProviderAndProviderUserId(AuthProvider provider, String providerUserId);
}
