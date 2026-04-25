package com.complaintmanagement.complaintsystem.controller;

import com.complaintmanagement.complaintsystem.dto.request.LoginRequestDTO;
import com.complaintmanagement.complaintsystem.dto.request.RegisterRequestDTO;
import com.complaintmanagement.complaintsystem.dto.response.ApiResponseDTO;
import com.complaintmanagement.complaintsystem.dto.response.AuthResponseDTO;
import com.complaintmanagement.complaintsystem.entity.User;
import com.complaintmanagement.complaintsystem.security.JwtUtil;
import com.complaintmanagement.complaintsystem.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // ── REGISTER ─────────────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<String>> register(
            @Valid @RequestBody RegisterRequestDTO dto) {

        userService.registerUser(dto);

        return ResponseEntity.ok(
                ApiResponseDTO.success("User registered successfully", null)
        );
    }

    // ── LOGIN ────────────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO dto) {

        // Step 1: Authenticate email + password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.getEmail(),
                        dto.getPassword()
                )
        );

        // Step 2: Load user details
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(dto.getEmail());

        // Step 3: Generate JWT token
        String token = jwtUtil.generateToken(userDetails.getUsername());

        // Step 4: Get full user info
        User user = userService.findByEmail(dto.getEmail());

        // Step 5: Build and return response
        AuthResponseDTO authResponse = AuthResponseDTO.builder()
                .token(token)
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();

        return ResponseEntity.ok(
                ApiResponseDTO.success("Login successful", authResponse)
        );
    }
}