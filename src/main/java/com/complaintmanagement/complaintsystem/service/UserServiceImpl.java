package com.complaintmanagement.complaintsystem.service;

import com.complaintmanagement.complaintsystem.exception.UserAlreadyExistsException;

import com.complaintmanagement.complaintsystem.dto.request.RegisterRequestDTO;
import com.complaintmanagement.complaintsystem.entity.User;
import com.complaintmanagement.complaintsystem.enums.Role;
import com.complaintmanagement.complaintsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User registerUser(RegisterRequestDTO dto) {

        // Check if email already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw  new UserAlreadyExistsException(dto.getEmail());
        }

        // Build new user object
        User newUser = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword())) // encrypt password
                .role(Role.USER) // default role is USER
                .build();

        // Save to database and return
        return userRepository.save(newUser);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }
}