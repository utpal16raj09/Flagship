package com.udhayan.flagship.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete; // [NEW]
import org.hibernate.annotations.Where;     // [NEW]

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// [NEW] 1. Override the delete command
@SQLDelete(sql = "UPDATE users SET is_active = false WHERE id = ?")
// [NEW] 2. Filter out inactive users automatically
@Where(clause = "is_active = true")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String picture;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String provider;
    private String providerId;

    // [NEW] 3. The Soft Delete Flag
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (!isActive) isActive = true; // Ensure default is true
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}