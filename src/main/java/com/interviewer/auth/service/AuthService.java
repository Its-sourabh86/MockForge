package com.interviewer.auth.service;

import com.interviewer.auth.dto.AuthConfigResponse;
import com.interviewer.auth.dto.LoginRequest;
import com.interviewer.auth.dto.RegisterRequest;
import com.interviewer.auth.entity.AuthIdentityEntity;
import com.interviewer.auth.repository.AuthIdentityRepository;
import com.interviewer.common.enums.AuthProvider;
import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.security.jwt.JwtService;
import com.interviewer.user.entity.UserEntity;
import com.interviewer.user.repository.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final AuthIdentityRepository authIdentityRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String cookieName;
    private final boolean cookieSecure;
    private final long expirationDays;
    private final String googleClientId;
    private final String githubClientId;
    private final String linkedinClientId;

    public AuthService(
            UserRepository userRepository,
            AuthIdentityRepository authIdentityRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.jwt.cookie-name:iq_token}") String cookieName,
            @Value("${app.jwt.cookie-secure:false}") boolean cookieSecure,
            @Value("${app.jwt.expiration-days:7}") long expirationDays,
            @Value("${spring.security.oauth2.client.registration.google.client-id:disabled}") String googleClientId,
            @Value("${spring.security.oauth2.client.registration.github.client-id:disabled}") String githubClientId,
            @Value("${spring.security.oauth2.client.registration.linkedin.client-id:disabled}") String linkedinClientId
    ) {
        this.userRepository = userRepository;
        this.authIdentityRepository = authIdentityRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
        this.expirationDays = expirationDays;
        this.googleClientId = googleClientId;
        this.githubClientId = githubClientId;
        this.linkedinClientId = linkedinClientId;
    }

    @Transactional
    public UserEntity register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        String username = req.username().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with this email already exists. Try logging in.");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("This username is already taken. Please choose another.");
        }

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setName(username);
        user.setGivenName(username);
        UserEntity saved = userRepository.save(user);
        log.info("New user registered: userId={}, username={}, email={}", saved.getId(), saved.getUsername(), saved.getEmail());
        return saved;
    }

    public UserEntity login(LoginRequest req) {
        String identifier = req.identifier().trim();
        UserEntity user = userRepository
                .findByEmailIgnoreCaseOrUsernameIgnoreCase(identifier, identifier)
                .orElseThrow(() -> {
                    log.warn("Login failed: unknown identifier={}", identifier);
                    return new BadRequestException("Invalid username/email or password.");
                });

        if (user.isBlocked()) {
            log.warn("Blocked user login attempt: userId={}", user.getId());
            throw new BadRequestException(ErrorCode.FORBIDDEN, "Your account has been suspended.");
        }
        if (user.getPasswordHash() == null) {
            log.warn("Password login attempted for OAuth-only userId={}", user.getId());
            throw new BadRequestException(
                    "This account uses Google, GitHub, or LinkedIn sign-in. Use that button to log in."
            );
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            log.warn("Login failed: wrong password for userId={}", user.getId());
            throw new BadRequestException("Invalid username/email or password.");
        }
        log.info("User logged in: userId={}, username={}", user.getId(), user.getUsername());
        return user;
    }

    @Transactional
    public UserEntity findOrLinkOAuthUser(
            AuthProvider provider,
            String providerUserId,
            String email,
            String name,
            String pictureUrl,
            String preferredHandle
    ) {
        Optional<AuthIdentityEntity> existingIdentity =
                authIdentityRepository.findByProviderAndProviderUserId(provider, providerUserId);

        if (existingIdentity.isPresent()) {
            UserEntity user = getById(existingIdentity.get().getUserId());
            if (user.isBlocked()) {
                throw new BadRequestException(ErrorCode.FORBIDDEN, "Your account has been suspended.");
            }
            refreshMissingProfileFields(user, name, pictureUrl);
            return userRepository.save(user);
        }

        String normalizedEmail = (email != null && !email.isBlank())
                ? email.trim().toLowerCase(Locale.ROOT)
                : provider.name().toLowerCase(Locale.ROOT) + "_" + providerUserId + "@oauth.local";

        UserEntity user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
        if (user != null) {
            if (user.isBlocked()) {
                throw new BadRequestException(ErrorCode.FORBIDDEN, "Your account has been suspended.");
            }
            refreshMissingProfileFields(user, name, pictureUrl);
            user = userRepository.save(user);
        } else {
            user = new UserEntity();
            user.setEmail(normalizedEmail);
            user.setUsername(generateUniqueUsername(preferredHandle, normalizedEmail));
            user.setName(name != null && !name.isBlank() ? name : user.getUsername());
            user.setGivenName(extractGivenName(name, user.getUsername()));
            user.setPictureUrl(pictureUrl);
            if (provider == AuthProvider.GOOGLE) {
                user.setGoogleSub(providerUserId);
            }
            user = userRepository.save(user);
        }

        AuthIdentityEntity identity = new AuthIdentityEntity();
        identity.setUserId(user.getId());
        identity.setProvider(provider);
        identity.setProviderUserId(providerUserId);
        authIdentityRepository.save(identity);
        return user;
    }

    public UserEntity getById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public UserEntity markSignedUp(UUID userId) {
        UserEntity user = getById(userId);
        user.setSignedUp(true);
        user.setUpdatedAt(Instant.now());
        return userRepository.save(user);
    }

    public AuthConfigResponse getConfig() {
        return new AuthConfigResponse(
                isEnabled(googleClientId),
                isEnabled(githubClientId),
                isEnabled(linkedinClientId)
        );
    }

    public ResponseCookie buildAuthCookie(UserEntity user) {
        String token = jwtService.generateToken(user);
        return ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(expirationDays))
                .build();
    }

    public ResponseCookie buildLogoutCookie() {
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
    }

    private static boolean isEnabled(String clientId) {
        return clientId != null && !clientId.isBlank() && !"disabled".equalsIgnoreCase(clientId);
    }

    private static void refreshMissingProfileFields(UserEntity user, String name, String pictureUrl) {
        if ((user.getName() == null || user.getName().isBlank()) && name != null && !name.isBlank()) {
            user.setName(name);
            user.setGivenName(extractGivenName(name, user.getUsername()));
        }
        if ((user.getPictureUrl() == null || user.getPictureUrl().isBlank()) && pictureUrl != null) {
            user.setPictureUrl(pictureUrl);
        }
        user.setUpdatedAt(Instant.now());
    }

    private static String extractGivenName(String name, String fallback) {
        if (name == null || name.isBlank()) {
            return fallback;
        }
        return name.trim().split("\\s+")[0];
    }

    private String generateUniqueUsername(String preferredHandle, String email) {
        String raw = (preferredHandle != null && !preferredHandle.isBlank())
                ? preferredHandle
                : email.split("@")[0];
        String cleaned = raw.replaceAll("[^a-zA-Z0-9_]", "_").replaceAll("_+", "_");
        if (cleaned.length() < 3) {
            cleaned = (cleaned + "_user").substring(0, Math.min(7, (cleaned + "_user").length()));
        }
        if (cleaned.length() > 19) {
            cleaned = cleaned.substring(0, 19);
        }

        if (!userRepository.existsByUsernameIgnoreCase(cleaned)) {
            return cleaned;
        }
        for (int i = 0; i < 10; i++) {
            int suffix = ThreadLocalRandom.current().nextInt(100, 9999);
            String candidate = cleaned + "_" + suffix;
            if (!userRepository.existsByUsernameIgnoreCase(candidate)) {
                return candidate;
            }
        }
        return "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
