package com.udhayan.flagship.service;

import com.udhayan.flagship.dto.UserRequestDTO;
import com.udhayan.flagship.dto.UserResponseDTO;
import com.udhayan.flagship.entity.User;
import org.springframework.data.domain.Page;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO dto);

    UserResponseDTO getUserById(Long id);

    Page<UserResponseDTO> getAllUsers(int page, int size, String sort);

    Page<UserResponseDTO> searchUsers(String query, int page, int size);

    UserResponseDTO updateUser(Long id, UserRequestDTO dto);

    void deleteUser(Long id);

    // [UPDATED] Method for Google OAuth
    // Now accepts 'picture' parameter to save the Google Avatar
// Update this signature
    User processOAuthPostLogin(String email, String name, String picture, String roleIntent);
}
