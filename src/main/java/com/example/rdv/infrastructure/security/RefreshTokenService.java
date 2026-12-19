package com.example.rdv.infrastructure.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);

    private final Map<UUID, RefreshTokenRecord> tokens = new ConcurrentHashMap<>();

    public UUID register(DemoUserPrincipal principal, Instant expiresAt) {
        UUID tokenId = UUID.randomUUID();
        tokens.put(tokenId, new RefreshTokenRecord(tokenId, principal.userId(), principal.getUsername(), expiresAt, false));
        log.debug("Registered refresh token tokenId={} userId={} expiresAt={}", tokenId, principal.userId(), expiresAt);
        return tokenId;
    }

    public void validate(UUID tokenId, DemoUserPrincipal principal) {
        RefreshTokenRecord record = tokens.get(tokenId);
        if (record == null || record.revoked() || record.expiresAt().isBefore(Instant.now())) {
            throw new InvalidTokenException("Refresh token invalide ou expire.");
        }
        if (!record.userId().equals(principal.userId()) || !record.username().equals(principal.getUsername())) {
            throw new InvalidTokenException("Refresh token non associe a cet utilisateur.");
        }
    }

    public void revoke(UUID tokenId) {
        tokens.computeIfPresent(tokenId, (id, existing) -> existing.asRevoked());
        log.debug("Revoked refresh token tokenId={}", tokenId);
    }

    public UUID rotate(UUID oldTokenId, DemoUserPrincipal principal, Instant expiresAt) {
        revoke(oldTokenId);
        return register(principal, expiresAt);
    }

    private record RefreshTokenRecord(
            UUID tokenId,
            UUID userId,
            String username,
            Instant expiresAt,
            boolean revoked
    ) {
        RefreshTokenRecord asRevoked() {
            return new RefreshTokenRecord(tokenId, userId, username, expiresAt, true);
        }
    }
}
