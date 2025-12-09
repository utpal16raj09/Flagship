package com.udhayan.flagship.controller;

import com.udhayan.flagship.dto.ApiResponse;
import com.udhayan.flagship.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ApiResponse<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileService.uploadFile(file);
            return new ApiResponse<>(true, "File uploaded successfully", Map.of("url", fileUrl));
        } catch (IOException e) {
            return new ApiResponse<>(false, "Upload failed: " + e.getMessage(), null);
        }
    }
}