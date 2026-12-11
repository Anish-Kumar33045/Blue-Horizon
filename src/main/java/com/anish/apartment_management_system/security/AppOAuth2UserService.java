package com.anish.apartment_management_system.security;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;

/**
 * GitHub often omits email on the main user profile. Fetch /user/emails when needed.
 */
@Component
public class AppOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final RestClient restClient = RestClient.create();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User user = delegate.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        if (!"github".equalsIgnoreCase(registrationId) || hasText(user.getAttribute("email"))) {
            return user;
        }

        try {
            JsonNode emails = restClient.get()
                    .uri("https://api.github.com/user/emails")
                    .header("Authorization", "Bearer " + userRequest.getAccessToken().getTokenValue())
                    .header("Accept", "application/vnd.github+json")
                    .retrieve()
                    .body(JsonNode.class);
            String email = pickEmail(emails);
            if (email == null) {
                return user;
            }
            Map<String, Object> attributes = new HashMap<>(user.getAttributes());
            attributes.put("email", email);
            String nameAttribute = userRequest.getClientRegistration()
                    .getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName();
            return new DefaultOAuth2User(user.getAuthorities(), attributes, nameAttribute);
        } catch (Exception ex) {
        System.err.println("GitHub email retrieval failed: " + ex.getMessage());
        ex.printStackTrace();
        return user;
    }
    }

    private static String pickEmail(JsonNode emails) {
        if (emails == null || !emails.isArray()) {
            return null;
        }
        String first = null;
        for (JsonNode node : emails) {
            String candidate = node.path("email").asText(null);
            if (!hasText(candidate)) {
                continue;
            }
            if (first == null) {
                first = candidate;
            }
            if (node.path("primary").asBoolean(false) && node.path("verified").asBoolean(true)) {
                return candidate;
            }
        }
        return first;
    }

    private static boolean hasText(Object value) {
        return value != null && !value.toString().isBlank();
    }
}
