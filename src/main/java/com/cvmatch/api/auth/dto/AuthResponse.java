package com.cvmatch.api.auth.dto;

public record AuthResponse(
        String token,
        String email
) {}
