package com.udhayan.flagship.config;

import com.udhayan.flagship.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity // Critical for @PreAuthorize if used in controllers
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // 1. PUBLIC ENDPOINTS
                .requestMatchers(
                        "/",
                        "/auth/**",           // Login/Auth routes
                        "/h2-console/**",     // Database Console
                        "/error",
                        "/login/**",
                        "/oauth2/**",
                        "/uploads/**"         // [NEW] Allow viewing uploaded images
                ).permitAll()

                // 2. ADMIN ONLY ENDPOINTS
                // This protects the new Analytics/Stats we just built
                .requestMatchers("/api/admin/**").hasAuthority("ADMIN")

                // 3. AUTHENTICATED USER ENDPOINTS
                // Explicitly secure the main API features
                .requestMatchers("/api/users/**", "/api/files/**").authenticated()

                // 4. CATCH-ALL
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
                .defaultSuccessUrl("/auth/google/success", true)
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // Allow H2 Console to work (it uses frames)
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}