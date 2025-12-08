package com.udhayan.flagship.service;

import com.udhayan.flagship.dto.UserRequestDTO;
import com.udhayan.flagship.dto.UserResponseDTO;
import org.springframework.data.domain.Page;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO dto);

    UserResponseDTO getUserById(Long id);

    Page<UserResponseDTO> getAllUsers(int page, int size, String sort);

    Page<UserResponseDTO> searchUsers(String query, int page, int size);

    UserResponseDTO updateUser(Long id, UserRequestDTO dto);

    void deleteUser(Long id);
}
