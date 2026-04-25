package com.complaintmanagement.complaintsystem.controller;

import com.complaintmanagement.complaintsystem.dto.response.ApiResponseDTO;
import com.complaintmanagement.complaintsystem.entity.Complaint;
import com.complaintmanagement.complaintsystem.repository.ComplaintRepository;
import com.complaintmanagement.complaintsystem.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;
    private final ComplaintRepository complaintRepository;

    // ── Upload Proof File ────────────────────────────────────────────
    @PostMapping("/complaints/{id}/upload")
    public ResponseEntity<ApiResponseDTO<String>> uploadFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        // Find the complaint
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found with id: " + id)
                );

        // Store the file
        String filename = fileStorageService.storeFile(file);

        // Update complaint with file path
        complaint.setFilePath(filename);
        complaintRepository.save(complaint);

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "File uploaded successfully!",
                        filename
                )
        );
    }

    // ── Download / View File ─────────────────────────────────────────
    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String filename) {

        try {
            // Load file path
            Path filePath = fileStorageService.loadFile(filename);
            Resource resource = new UrlResource(filePath.toUri());

            // Check if file exists
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            // Determine content type
            String contentType = "application/octet-stream";
            if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
                contentType = "image/jpeg";
            } else if (filename.endsWith(".png")) {
                contentType = "image/png";
            } else if (filename.endsWith(".pdf")) {
                contentType = "application/pdf";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + filename + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}