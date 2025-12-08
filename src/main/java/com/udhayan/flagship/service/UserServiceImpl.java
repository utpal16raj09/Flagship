package com.udhayan.flagship.service;

import com.udhayan.flagship.dto.UserRequestDTO;
import com.udhayan.flagship.dto.UserResponseDTO;
import com.udhayan.flagship.entity.Role;
import com.udhayan.flagship.entity.User;
import com.udhayan.flagship.exception.ResourceNotFoundException;
import com.udhayan.flagship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // [IMPORTANT] Required for delete to work

import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    private static final DateTimeFormatter formatter
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final java.util.List<String> ALLOWED_SORT
            = java.util.List.of("id", "name", "email", "createdAt");

    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.USER)
                .build();

        userRepository.save(user);
        return map(user);
    }

    @Override
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return map(user);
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

        return userRepository.findAll(pageable).map(this::map);
    }

    // ==========================================
    //  OAUTH2 LOGIC (Dual Login Support)
    // ==========================================
    @Override
    public User processOAuthPostLogin(String email, String name, String picture, String roleIntent) {

        // [UPDATED] Use the RAW finder to check for existing users (even deleted ones)
        Optional<User> existUser = userRepository.findByEmailRaw(email);

        // Convert String intent to Enum
        Role targetRole = roleIntent.equals("ADMIN") ? Role.ADMIN : Role.USER;

        if (existUser.isPresent()) {
            User user = existUser.get();

            // [NEW] Resurrection Logic: If they were deleted, reactivate them!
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
                .isActive(true) // Ensure new users are active
                .build();

        return userRepository.save(newUser);
    }

    @Override
    public Page<UserResponseDTO> searchUsers(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository
                .findByEmailContainingIgnoreCase(query, pageable)
                .map(this::map);
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // [NEW] 1. Check if email is being changed, and if the new email is already taken
        if (!dto.getEmail().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Email already in use by another account");
            }
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        // [NEW] 2. Only hash/update password if user typed a new one
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        userRepository.save(user);
        return map(user);
    }

    @Override
    @Transactional // [IMPORTANT] Ensures the delete/soft-delete is committed
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }

    private UserResponseDTO map(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPicture(),
                user.getCreatedAt() != null ? user.getCreatedAt().format(formatter) : null,
                user.getUpdatedAt() != null ? user.getUpdatedAt().format(formatter) : null
        );
    }
}
