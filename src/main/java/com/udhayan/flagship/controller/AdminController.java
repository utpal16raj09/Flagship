package com.udhayan.flagship.controller;

import com.udhayan.flagship.dto.ApiResponse;
import com.udhayan.flagship.dto.DashboardStatsDTO;
import com.udhayan.flagship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    @GetMapping("/stats")
    // [SECURITY] Ensure only Admins can access this
    // Note: You must enable @EnableMethodSecurity in SecurityConfig for this annotation to work
    // OR we can rely on the SecurityConfig URL matching. Let's rely on SecurityConfig for now.
    public ApiResponse<DashboardStatsDTO> getDashboardStats() {
        
        long total = userRepository.count();
        long active = userRepository.countByIsActiveTrue();
        
        // Dummy Growth Data (e.g., users gained per month: Jan, Feb, Mar...)
        List<Integer> growth = Arrays.asList(10, 15, 25, 40, 60, 90, 120);

        DashboardStatsDTO stats = new DashboardStatsDTO(total, active, growth);
        
        return new ApiResponse<>(true, "Admin stats fetched", stats);
    }
}