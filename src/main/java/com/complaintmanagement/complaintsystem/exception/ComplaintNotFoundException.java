package com.complaintmanagement.complaintsystem.exception;

public class ComplaintNotFoundException extends RuntimeException {

    public ComplaintNotFoundException(Long id) {
        super("Complaint not found with id: " + id);
    }

    public ComplaintNotFoundException(String message) {
        super(message);
    }
}