package com.complaintmanagement.complaintsystem.service;

import com.complaintmanagement.complaintsystem.dto.request.RegisterRequestDTO;
import com.complaintmanagement.complaintsystem.entity.User;

public interface UserService {

    // Register a new user
    User registerUser(RegisterRequestDTO dto);

    // Find user by email
    User findByEmail(String email);
}