package com.complaintmanagement.complaintsystem.controller;

import com.complaintmanagement.complaintsystem.dto.response.ApiResponseDTO;
import com.complaintmanagement.complaintsystem.enums.ComplaintStatus;
import com.complaintmanagement.complaintsystem.enums.Priority;
import com.complaintmanagement.complaintsystem.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final ComplaintRepository complaintRepository;

    // ── Analytics Summary (ADMIN ONLY) ───────────────────────────────
    @GetMapping("/summary")
    public ResponseEntity<ApiResponseDTO<Map<String, Object>>> getSummary(
            Authentication authentication) {

        // Check if user is ADMIN
        boolean isAdmin = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponseDTO.error(
                            "Access denied! Only ADMIN can view analytics."
                    ));
        }

        // Build analytics data
        Map<String, Object> analytics = new LinkedHashMap<>();

        // ── Total Complaints ─────────────────────────────────────────
        analytics.put("totalComplaints", complaintRepository.count());

        // ── Count by Status ──────────────────────────────────────────
        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put("PENDING",
                complaintRepository.countByStatus(ComplaintStatus.PENDING));
        byStatus.put("IN_PROGRESS",
                complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS));
        byStatus.put("RESOLVED",
                complaintRepository.countByStatus(ComplaintStatus.RESOLVED));
        byStatus.put("REJECTED",
                complaintRepository.countByStatus(ComplaintStatus.REJECTED));
        analytics.put("byStatus", byStatus);

        // ── Count by Priority ────────────────────────────────────────
        Map<String, Long> byPriority = new LinkedHashMap<>();
        byPriority.put("HIGH",
                complaintRepository.countByPriority(Priority.HIGH));
        byPriority.put("MEDIUM",
                complaintRepository.countByPriority(Priority.MEDIUM));
        byPriority.put("LOW",
                complaintRepository.countByPriority(Priority.LOW));
        analytics.put("byPriority", byPriority);

        // ── Anonymous vs Named ───────────────────────────────────────
        long totalComplaints = complaintRepository.count();
        long anonymousCount = complaintRepository
                .findByIsAnonymous(true).size();
        long namedCount = totalComplaints - anonymousCount;

        Map<String, Long> byAnonymity = new LinkedHashMap<>();
        byAnonymity.put("anonymous", anonymousCount);
        byAnonymity.put("named", namedCount);
        analytics.put("byAnonymity", byAnonymity);

        return ResponseEntity.ok(
                ApiResponseDTO.success("Analytics summary", analytics)
        );
    }
}