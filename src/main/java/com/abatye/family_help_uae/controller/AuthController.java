package com.abatye.family_help_uae.controller;

import com.abatye.family_help_uae.dto.JwtResponse;
import com.abatye.family_help_uae.dto.LoginRequest;
import com.abatye.family_help_uae.dto.SignupRequest;
import com.abatye.family_help_uae.model.Family;
import com.abatye.family_help_uae.security.jwt.JwtUtils;
import com.abatye.family_help_uae.security.services.UserDetailsImpl;
import com.abatye.family_help_uae.service.FamilyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling authentication requests (Sign Up and Sign In).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for family registration and login")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final FamilyService familyService;
    private final JwtUtils jwtUtils;

    @PostMapping("/signin")
    @Operation(summary = "Authenticate a family", description = "Validates credentials and returns a JWT token.")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getEmail(),
                userDetails.getFamilyName()));
    }

    @PostMapping("/signup")
    @Operation(summary = "Register a new family", description = "Creates a new family account.")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (familyService.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body("Error: Email is already in use!");
        }

        // Create new family account
        Family family = Family.builder()
                .familyName(signUpRequest.getFamilyName())
                .email(signUpRequest.getEmail())
                .passwordHash(signUpRequest.getPassword()) // Service will hash it
                .address(signUpRequest.getAddress())
                .phone(signUpRequest.getPhone())
                .role("ROLE_USER")
                .build();

        familyService.save(family);

        return ResponseEntity.ok("Family registered successfully!");
    }
}
