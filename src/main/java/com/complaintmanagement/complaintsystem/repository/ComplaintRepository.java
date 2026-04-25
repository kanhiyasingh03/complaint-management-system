package com.complaintmanagement.complaintsystem.repository;

import com.complaintmanagement.complaintsystem.entity.Complaint;
import com.complaintmanagement.complaintsystem.enums.ComplaintStatus;
import com.complaintmanagement.complaintsystem.enums.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    // Find complaints by anonymous flag
    List<Complaint> findByIsAnonymous(Boolean isAnonymous);
    // Find all complaints by status (e.g. all PENDING complaints)
    List<Complaint> findByStatus(ComplaintStatus status);

    // Find all complaints by priority (e.g. all HIGH priority)
    List<Complaint> findByPriority(Priority priority);

    // Find all complaints filed by a specific user
    List<Complaint> findByUserId(Long userId);

    // Find by both status AND priority together
    List<Complaint> findByStatusAndPriority(ComplaintStatus status, Priority priority);

    // Search complaints by category keyword
    List<Complaint> findByCategoryContainingIgnoreCase(String category);

    // Count complaints by status (used in analytics)
    Long countByStatus(ComplaintStatus status);

    // Count complaints by priority (used in analytics)
    Long countByPriority(Priority priority);
}