package com.complaintmanagement.complaintsystem.service;

import com.complaintmanagement.complaintsystem.dto.request.ComplaintRequestDTO;
import com.complaintmanagement.complaintsystem.dto.response.ComplaintResponseDTO;
import com.complaintmanagement.complaintsystem.enums.ComplaintStatus;
import com.complaintmanagement.complaintsystem.enums.Priority;

import java.util.List;

public interface ComplaintService {

    // Create a new complaint
    ComplaintResponseDTO createComplaint(ComplaintRequestDTO dto, String userEmail);

    // Get all complaints
    List<ComplaintResponseDTO> getAllComplaints();

    // Get single complaint by ID
    ComplaintResponseDTO getComplaintById(Long id);

    // Update complaint status — admin only
    ComplaintResponseDTO updateComplaintStatus(Long id, ComplaintStatus status);

    // Filter complaints by priority
    List<ComplaintResponseDTO> filterByPriority(Priority priority);

    // Filter complaints by status
    List<ComplaintResponseDTO> filterByStatus(ComplaintStatus status);

    // Delete complaint — admin only
    void deleteComplaint(Long id);
}