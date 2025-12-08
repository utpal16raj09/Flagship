package com.udhayan.flagship.controller;

import com.udhayan.flagship.entity.Role; // Import Role
import com.udhayan.flagship.entity.User;
import com.udhayan.flagship.security.JwtService;
import com.udhayan.flagship.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession; // Import Session
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam; // Import RequestParam

import java.io.IOException;

@Controller
public class OAuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public OAuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // ==========================================
    // 1. LOGIN TRIGGER (USER vs ADMIN)
    // ==========================================
    
    // Normal User Login
    @GetMapping("/auth/login/google")
    public String triggerGoogleLogin(HttpSession session) {
        session.setAttribute("login_role", "USER"); // Save intent
        return "redirect:/oauth2/authorization/google";
    }

    // Admin Login (DEV MODE ONLY)
    @GetMapping("/auth/login/google/admin")
    public String triggerGoogleAdminLogin(HttpSession session) {
        session.setAttribute("login_role", "ADMIN"); // Save intent
        return "redirect:/oauth2/authorization/google";
    }

    // ==========================================
    // 2. SUCCESS HANDLER
    // ==========================================
    @GetMapping("/auth/google/success")
    public void googleLoginSuccess(Authentication authentication, HttpServletResponse response, HttpSession session) throws IOException {
        
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauth2User = token.getPrincipal();

        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");

        // 1. Check intent from Session (Default to USER if missing)
        String roleIntent = (String) session.getAttribute("login_role");
        if (roleIntent == null) roleIntent = "USER";

        // 2. Create or Retrieve User
        // We pass the "Intent" to the service so it can Force Update the role
        User user = userService.processOAuthPostLogin(email, name, picture, roleIntent);

        // 3. Generate Token
        String jwtToken = jwtService.generateToken(user.getEmail(), user.getRole());

        response.sendRedirect(frontendUrl + "/oauth/callback?token=" + jwtToken);
    }
}