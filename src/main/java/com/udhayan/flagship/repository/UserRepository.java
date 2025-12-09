package com.udhayan.flagship.repository;

import com.udhayan.flagship.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    // Raw Query to find users even if they are "Soft Deleted"
    // This bypasses the @Where(clause="is_active=true")
    @Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
    Optional<User> findByEmailRaw(String email);

    // [NEW] For Admin Dashboard - Count Active Users
    // This uses Spring Data JPA naming convention to automatically generate the query
    long countByIsActiveTrue();
}