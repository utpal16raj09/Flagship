package com.udhayan.flagship.service;

import com.udhayan.flagship.dto.UserRequestDTO;
import com.udhayan.flagship.dto.UserResponseDTO;
import com.udhayan.flagship.entity.Role;
import com.udhayan.flagship.entity.User;
import com.udhayan.flagship.exception.ResourceNotFoundException;
import com.udhayan.flagship.mapper.UserMapper; // [NEW] Import Mapper
import com.udhayan.flagship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserMapper userMapper; // [NEW] Inject Mapper

    private static final java.util.List<String> ALLOWED_SORT =
            java.util.List.of("id", "name", "email", "createdAt");

    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        // [UPDATED] Use Mapper to create Entity
        User user = userMapper.toEntity(dto);
        
        // Set fields not handled by simple mapping
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.USER);

        userRepository.save(user);
        
        // [UPDATED] Use Mapper for Response
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user); // [UPDATED]
    }

    @Override
    public Page<UserResponseDTO> getAllUsers(int page, int size, String sort) {
        String[] s = sort.split(",");
        String field = s[0];
        String dir = s.length > 1 ? s[1] : "asc";

        if (!ALLOWED_SORT.contains(field)) {
            field = "id";
        }

        Sort sortObj = dir.equalsIgnoreCase("desc")
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();

        Pageable pageable = PageRequest.of(page, size, sortObj);

        // [UPDATED] Use Mapper reference
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    // ==========================================
    //  OAUTH2 LOGIC (Dual Login Support)
    // ==========================================
    @Override
    public User processOAuthPostLogin(String email, String name, String picture, String roleIntent) {

        // Use the RAW finder to check for existing users (even deleted ones)
        Optional<User> existUser = userRepository.findByEmailRaw(email);

        // Convert String intent to Enum
        Role targetRole = roleIntent.equals("ADMIN") ? Role.ADMIN : Role.USER;

        if (existUser.isPresent()) {
            User user = existUser.get();

            // Resurrection Logic: If they were deleted, reactivate them!
            if (!user.isActive()) {
                user.setActive(true);
            }

            user.setPicture(picture);
            if (user.getProvider() == null) {
                user.setProvider("GOOGLE");
            }

            // Update role based on login button
            user.setRole(targetRole);

            return userRepository.save(user);
        }

        // New User Creation
        User newUser = User.builder()
                .name(name)
                .email(email)
                .picture(picture)
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .role(targetRole)
                .provider("GOOGLE")
                .isActive(true)
                .build();

        return userRepository.save(newUser);
    }

    @Override
    public Page<UserResponseDTO> searchUsers(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository
                .findByEmailContainingIgnoreCase(query, pageable)
                .map(userMapper::toResponse); // [UPDATED]
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 1. Check if email is being changed, and if the new email is already taken
        if (!dto.getEmail().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Email already in use by another account");
            }
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        // 2. Only hash/update password if user typed a new one
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        userRepository.save(user);
        return userMapper.toResponse(user); // [UPDATED]
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }

    // [DELETED] The manual map(User user) method is gone!
}