package com.example.rdv.infrastructure.security.dto;

import java.util.UUID;

public record TokenPairResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresInMinutes,
        long refreshTokenExpiresInMinutes,
        UUID userId,
        String username,
        String role
) {
}
