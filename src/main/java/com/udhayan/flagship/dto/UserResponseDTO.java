package com.udhayan.flagship.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String picture; // [NEW] Added field
    private String createdAt;
    private String updatedAt;
}