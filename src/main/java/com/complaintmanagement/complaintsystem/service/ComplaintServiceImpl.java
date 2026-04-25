package com.complaintmanagement.complaintsystem.service;

import com.complaintmanagement.complaintsystem.exception.ComplaintNotFoundException;

import com.complaintmanagement.complaintsystem.dto.request.ComplaintRequestDTO;
import com.complaintmanagement.complaintsystem.dto.response.ComplaintResponseDTO;
import com.complaintmanagement.complaintsystem.entity.Complaint;
import com.complaintmanagement.complaintsystem.entity.User;
import com.complaintmanagement.complaintsystem.enums.ComplaintStatus;
import com.complaintmanagement.complaintsystem.enums.Priority;
import com.complaintmanagement.complaintsystem.repository.ComplaintRepository;
import com.complaintmanagement.complaintsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final PriorityService priorityService;

    @Override
    public ComplaintResponseDTO createComplaint(ComplaintRequestDTO dto, String userEmail) {

        // Step 1: Auto-assign priority using our smart engine
        Priority assignedPriority = priorityService.assignPriority(
                dto.getTitle(),
                dto.getDescription()
        );

        // Step 2: Find the user (null if anonymous)
        User user = null;
        if (!dto.getIsAnonymous()) {
            user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
        }

        // Step 3: Build and save the complaint
        Complaint complaint = Complaint.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .status(ComplaintStatus.PENDING)
                .priority(assignedPriority)
                .isAnonymous(dto.getIsAnonymous())
                .user(user)
                .build();

        Complaint savedComplaint = complaintRepository.save(complaint);

        // Step 4: Convert to DTO and return
        return mapToResponseDTO(savedComplaint);
    }

    @Override
    public List<ComplaintResponseDTO> getAllComplaints() {
        return complaintRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ComplaintResponseDTO getComplaintById(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException(id));
        return mapToResponseDTO(complaint);
    }

    @Override
    public ComplaintResponseDTO updateComplaintStatus(Long id, ComplaintStatus status) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException(id));

        complaint.setStatus(status);
        Complaint updatedComplaint = complaintRepository.save(complaint);
        return mapToResponseDTO(updatedComplaint);
    }

    @Override
    public List<ComplaintResponseDTO> filterByPriority(Priority priority) {
        return complaintRepository.findByPriority(priority)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ComplaintResponseDTO> filterByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteComplaint(Long id) {
        if (!complaintRepository.existsById(id)) {
            throw new ComplaintNotFoundException(id);
        }
        complaintRepository.deleteById(id);
    }

    // ── Private helper — converts Entity to DTO ──────────────────────
    private ComplaintResponseDTO mapToResponseDTO(Complaint complaint) {

        // Safely get userName — avoid LazyInitializationException
        String userName = null;
        if (!complaint.getIsAnonymous() && complaint.getUser() != null) {
            try {
                userName = complaint.getUser().getName();
            } catch (Exception e) {
                userName = null;
            }
        }

        return ComplaintResponseDTO.builder()
                .id(complaint.getId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .category(complaint.getCategory())
                .status(complaint.getStatus())
                .priority(complaint.getPriority())
                .isAnonymous(complaint.getIsAnonymous())
                .filePath(complaint.getFilePath())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .userName(userName)
                .build();
    }
}