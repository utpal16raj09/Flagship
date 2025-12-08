package com.udhayan.flagship.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken; 
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
public class OAuthController {

    private final OAuth2AuthorizedClientService clientService;

    public OAuthController(OAuth2AuthorizedClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/auth/login/google")
    public String triggerGoogleLogin() {
        return "redirect:/oauth2/authorization/google";
    }

    @GetMapping("/auth/google/success")
    @ResponseBody
    public Object success(Authentication authentication) {

        // Step 1: validate auth
        if (authentication == null) {
            return Map.of("error", "authentication is NULL");
        }

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            return Map.of("error", "NOT an OAuth2AuthenticationToken");
        }

        OAuth2User user = oauthToken.getPrincipal();
        if (user == null) {
            return Map.of("error", "OAuth2User is NULL");
        }

        // Step 2: load authorized client
        String clientRegistrationId = oauthToken.getAuthorizedClientRegistrationId();

        OAuth2AuthorizedClient client =
                clientService.loadAuthorizedClient(
                        clientRegistrationId,
                        oauthToken.getName()
                );

        if (client == null) {
            return Map.of("error", "AuthorizedClient is NULL");
        }

        // Step 3: return user info
        return Map.of(
                "name", user.getAttribute("name"),
                "email", user.getAttribute("email"),
                "googleId", user.getName(),
                "picture", user.getAttribute("picture")
        );
    }
}
