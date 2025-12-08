package com.udhayan.flagship.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor   // REQUIRED for 3-argument constructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
}
