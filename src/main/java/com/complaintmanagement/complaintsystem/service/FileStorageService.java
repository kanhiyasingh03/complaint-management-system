package com.complaintmanagement.complaintsystem.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    // Allowed file types
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/gif",
            "application/pdf"
    );

    // Max file size: 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    // ── Store File ───────────────────────────────────────────────────
    public String storeFile(MultipartFile file) {

        // Validate file is not empty
        if (file.isEmpty()) {
            throw new RuntimeException("Cannot upload empty file!");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new RuntimeException(
                    "Invalid file type! Allowed: JPG, PNG, GIF, PDF"
            );
        }

        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException(
                    "File too large! Maximum size is 10MB"
            );
        }

        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();
            Files.createDirectories(uploadPath);

            // Generate unique filename to avoid conflicts
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename
                    .substring(originalFilename.lastIndexOf("."));
            String uniqueFilename = UUID.randomUUID().toString()
                    + fileExtension;

            // Save file to upload directory
            Path targetLocation = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(),
                    targetLocation,
                    StandardCopyOption.REPLACE_EXISTING);

            return uniqueFilename;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not store file. Please try again! " + e.getMessage()
            );
        }
    }

    // ── Load File ────────────────────────────────────────────────────
    public Path loadFile(String filename) {
        return Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize()
                .resolve(filename);
    }

    // ── Delete File ──────────────────────────────────────────────────
    public void deleteFile(String filename) {
        try {
            Path filePath = loadFile(filename);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not delete file: " + e.getMessage()
            );
        }
    }
}