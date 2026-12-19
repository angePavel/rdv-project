package com.example.rdv.infrastructure.security.dto;

import java.util.UUID;

public record CurrentUserResponse(
        UUID userId,
        String username,
        String role
) {
}
