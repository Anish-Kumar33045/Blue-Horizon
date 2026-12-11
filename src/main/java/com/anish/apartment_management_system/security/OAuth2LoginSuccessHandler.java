package com.anish.apartment_management_system.security;

import com.anish.apartment_management_system.entity.enums.AuthProvider;
import com.anish.apartment_management_system.entity.User;
import com.anish.apartment_management_system.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(
            UserRepository userRepository,
            JwtTokenProvider jwtTokenProvider,
            @Value("${app.frontend.url}") String frontendUrl) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {


        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauthUser = oauthToken.getPrincipal();
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();

        AuthProvider provider = "github".equalsIgnoreCase(registrationId)
                ? AuthProvider.GITHUB
                : AuthProvider.GOOGLE;

        System.out.println("===== OAuth2 SUCCESS =====");
        System.out.println("Provider: " + registrationId);
        System.out.println("OAuth attributes: " + oauthUser.getAttributes());

        String email = extractEmail(oauthUser);
        if (email == null || email.isBlank()) {
            getRedirectStrategy().sendRedirect(request, response,
                    frontendUrl + "/login?error=oauth_email_missing");
            return;
        }

        System.out.println("OAuth email: " + email);

        // Only allow users that already exist in the system (created by admin)
        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
        if (userOpt.isEmpty()) {
            getRedirectStrategy().sendRedirect(request, response,
                    frontendUrl + "/login?error=account_not_found");
            return;
        }

        User user = userOpt.get();

        System.out.println("User email: " + user.getEmail());
        System.out.println("User role: " + user.getRole());

        if (!user.isActive()) {
            getRedirectStrategy().sendRedirect(request, response,
                    frontendUrl + "/login?error=account_inactive");
            return;
        }

        System.out.println("Generating JWT...");

        // Update provider if user previously logged in with LOCAL credentials
        if (user.getAuthProvider() == AuthProvider.LOCAL) {
            user.setAuthProvider(provider);
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        String jwt = jwtTokenProvider.generateToken(new UserPrincipal(user));
        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendUrl + "/oauth/callback")
                .queryParam("token", jwt)
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    private String extractEmail(OAuth2User user) {
        Object email = user.getAttributes().get("email");
        if (email != null && !email.toString().isBlank()) {
            return email.toString();
        }
        // GitHub may hide email; try nested emails list if present via attributes
        Object emails = user.getAttributes().get("emails");
        if (emails instanceof List<?> list && !list.isEmpty()) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    Object value = map.get("email");
                    if (value != null && !value.toString().isBlank()) {
                        return value.toString();
                    }
                }
            }
        }
            return null;
    }
}
