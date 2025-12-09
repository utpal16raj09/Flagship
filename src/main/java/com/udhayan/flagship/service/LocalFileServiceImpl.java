package com.udhayan.flagship.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class LocalFileServiceImpl implements FileService {

    // Folder where images will be saved
    private final String uploadDir = "uploads/";

    @Value("${app.backend.url:http://localhost:8080}")
    private String backendUrl;

    @Override
    public String uploadFile(MultipartFile file) throws IOException {
        // 1. Create directory if it doesn't exist
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 2. Generate unique filename (to prevent overwriting)
        String originalName = file.getOriginalFilename();
        String extension = originalName.substring(originalName.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + extension;

        // 3. Save file to disk
        Path filePath = Paths.get(uploadDir + newFileName);
        Files.write(filePath, file.getBytes());

        // 4. Return the public URL
        // Example: http://localhost:8080/uploads/abc-123.jpg
        return backendUrl + "/uploads/" + newFileName;
    }
}