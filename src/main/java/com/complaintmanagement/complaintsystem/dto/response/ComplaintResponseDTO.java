package com.complaintmanagement.complaintsystem.dto.response;

import com.complaintmanagement.complaintsystem.enums.ComplaintStatus;
import com.complaintmanagement.complaintsystem.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ComplaintResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String category;
    private ComplaintStatus status;
    private Priority priority;
    private Boolean isAnonymous;
    private String filePath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Will be null if complaint is anonymous
    private String userName;
}