package com.abatye.family_help_uae.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO for authentication responses containing the JWT.
 */
@Data
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private Long id;
    private String email;
    private String familyName;
}
