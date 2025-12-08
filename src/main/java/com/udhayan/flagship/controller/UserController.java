package com.udhayan.flagship.controller;

import com.udhayan.flagship.dto.ApiResponse;
import com.udhayan.flagship.dto.UserRequestDTO;
import com.udhayan.flagship.dto.UserResponseDTO;
import com.udhayan.flagship.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize; // [IMPORTANT] Import for security
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ApiResponse<UserResponseDTO> create(@RequestBody UserRequestDTO dto) {
        return new ApiResponse<>(
                true,
                "User created successfully",
                userService.createUser(dto)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponseDTO> getById(@PathVariable Long id) {
        return new ApiResponse<>(
                true,
                "User fetched",
                userService.getUserById(id)
        );
    }

    @GetMapping
    public ApiResponse<Page<UserResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {
        return new ApiResponse<>(
                true,
                "Users fetched",
                userService.getAllUsers(page, size, sort)
        );
    }

    @GetMapping("/search")
    public ApiResponse<Page<UserResponseDTO>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return new ApiResponse<>(
                true,
                "Search results",
                userService.searchUsers(query, page, size)
        );
    }

    // [SECURED] Update User - Locked to ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')") 
    public ApiResponse<UserResponseDTO> update(
            @PathVariable Long id,
            @RequestBody UserRequestDTO dto
    ) {
        return new ApiResponse<>(
                true,
                "User updated successfully",
                userService.updateUser(id, dto)
        );
    }

    // [SECURED] Delete User - Locked to ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return new ApiResponse<>(
                true,
                "User deleted",
                null
        );
    }
}