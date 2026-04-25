package com.complaintmanagement.complaintsystem.controller;

import com.complaintmanagement.complaintsystem.dto.request.ComplaintRequestDTO;
import com.complaintmanagement.complaintsystem.dto.response.ApiResponseDTO;
import com.complaintmanagement.complaintsystem.dto.response.ComplaintResponseDTO;
import com.complaintmanagement.complaintsystem.enums.ComplaintStatus;
import com.complaintmanagement.complaintsystem.enums.Priority;
import com.complaintmanagement.complaintsystem.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    // ── CREATE COMPLAINT ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<ApiResponseDTO<ComplaintResponseDTO>> createComplaint(
            @Valid @RequestBody ComplaintRequestDTO dto,
            Authentication authentication) {

        String userEmail = authentication.getName();
        ComplaintResponseDTO response = complaintService.createComplaint(dto, userEmail);
        return ResponseEntity.ok(
                ApiResponseDTO.success("Complaint created successfully", response)
        );
    }

    // ── GET ALL COMPLAINTS ───────────────────────────────────────────
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<ComplaintResponseDTO>>> getAllComplaints() {
        List<ComplaintResponseDTO> complaints = complaintService.getAllComplaints();
        return ResponseEntity.ok(
                ApiResponseDTO.success("Complaints retrieved successfully", complaints)
        );
    }

    // ── GET COMPLAINT BY ID ──────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ComplaintResponseDTO>> getComplaintById(
            @PathVariable Long id) {
        ComplaintResponseDTO complaint = complaintService.getComplaintById(id);
        return ResponseEntity.ok(
                ApiResponseDTO.success("Complaint found", complaint)
        );
    }

    // ── FILTER COMPLAINTS ────────────────────────────────────────────
    @GetMapping("/filter")
    public ResponseEntity<ApiResponseDTO<List<ComplaintResponseDTO>>> filterComplaints(
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) ComplaintStatus status) {

        List<ComplaintResponseDTO> result;
        if (priority != null) {
            result = complaintService.filterByPriority(priority);
        } else if (status != null) {
            result = complaintService.filterByStatus(status);
        } else {
            result = complaintService.getAllComplaints();
        }
        return ResponseEntity.ok(
                ApiResponseDTO.success("Filtered complaints retrieved", result)
        );
    }

    // ── UPDATE STATUS (ADMIN ONLY) ───────────────────────────────────
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponseDTO<ComplaintResponseDTO>> updateStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status,
            Authentication authentication) {

        // Manual role check
        boolean isAdmin = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponseDTO.error(
                            "Access denied! Only ADMIN can update complaint status."
                    ));
        }

        ComplaintResponseDTO updated = complaintService.updateComplaintStatus(id, status);
        return ResponseEntity.ok(
                ApiResponseDTO.success("Complaint status updated successfully", updated)
        );
    }

    // ── DELETE COMPLAINT (ADMIN ONLY) ────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<String>> deleteComplaint(
            @PathVariable Long id,
            Authentication authentication) {

        // Manual role check
        boolean isAdmin = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponseDTO.error(
                            "Access denied! Only ADMIN can delete complaints."
                    ));
        }

        complaintService.deleteComplaint(id);
        return ResponseEntity.ok(
                ApiResponseDTO.success("Complaint deleted successfully", null)
        );
    }
}