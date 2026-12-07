package com.interviewer.security.oauth;

import com.interviewer.auth.service.AuthService;
import com.interviewer.common.enums.AuthProvider;
import com.interviewer.user.entity.UserEntity;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

    private final AuthService authService;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(
            AuthService authService,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl
    ) {
        this.authService = authService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauthUser = oauthToken.getPrincipal();
        String regId = oauthToken.getAuthorizedClientRegistrationId().toLowerCase();
        Map<String, Object> attrs = oauthUser.getAttributes();

        AuthProvider provider = switch (regId) {
            case "google" -> AuthProvider.GOOGLE;
            case "github" -> AuthProvider.GITHUB;
            case "linkedin" -> AuthProvider.LINKEDIN;
            default -> throw new IllegalStateException("Unsupported OAuth2 provider: " + regId);
        };

        String providerUserId = switch (provider) {
            case GITHUB -> str(attrs.get("id"));
            case GOOGLE, LINKEDIN -> str(attrs.get("sub"));
        };

        String email = str(attrs.get("email"));
        String name = str(attrs.get("name"));
        String pictureUrl = switch (provider) {
            case GITHUB -> str(attrs.get("avatar_url"));
            case GOOGLE, LINKEDIN -> str(attrs.get("picture"));
        };
        String preferredHandle = (provider == AuthProvider.GITHUB) ? str(attrs.get("login")) : null;

        UserEntity user = authService.findOrLinkOAuthUser(
                provider,
                providerUserId,
                email,
                name,
                pictureUrl,
                preferredHandle
        );

        ResponseCookie cookie = authService.buildAuthCookie(user);
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        String targetUrl = frontendUrl + (user.isSignedUp() ? "/#/home" : "/#/onboarding");
        log.info("OAuth2 login success: provider={}, userId={}, redirecting to {}", provider, user.getId(), targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private static String str(Object value) {
        return value != null ? String.valueOf(value) : null;
    }
}
