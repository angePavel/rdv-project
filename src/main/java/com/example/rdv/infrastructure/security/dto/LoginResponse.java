package com.example.rdv.infrastructure.security.dto;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMinutes,
        UUID userId,
        String username,
        String role
) {
}
