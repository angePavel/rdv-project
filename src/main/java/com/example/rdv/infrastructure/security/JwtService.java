package com.example.rdv.infrastructure.security;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TYPE = "type";
    private static final String CLAIM_TOKEN_ID = "tokenId";
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    private final SecurityProperties securityProperties;
    private SecretKey signingKey;

    public JwtService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    @PostConstruct
    void init() {
        byte[] keyBytes = securityProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(DemoUserPrincipal principal) {
        return buildToken(principal, ACCESS_TOKEN, securityProperties.getJwtExpirationMinutes(), UUID.randomUUID());
    }

    public String generateRefreshToken(DemoUserPrincipal principal, UUID tokenId) {
        return buildToken(principal, REFRESH_TOKEN, securityProperties.getRefreshTokenExpirationMinutes(), tokenId);
    }

    public DemoUserPrincipal parseAccessToken(String token) {
        Claims claims = parseClaims(token);
        validateType(claims, ACCESS_TOKEN);
        return toPrincipal(claims);
    }

    public ParsedRefreshToken parseRefreshToken(String token) {
        Claims claims = parseClaims(token);
        validateType(claims, REFRESH_TOKEN);
        return new ParsedRefreshToken(
                UUID.fromString(claims.get(CLAIM_TOKEN_ID, String.class)),
                toPrincipal(claims),
                claims.getExpiration().toInstant()
        );
    }

    private String buildToken(DemoUserPrincipal principal, String type, long expirationMinutes, UUID tokenId) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(expirationMinutes, ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(principal.getUsername())
                .claim(CLAIM_USER_ID, principal.userId().toString())
                .claim(CLAIM_ROLE, principal.role().name())
                .claim(CLAIM_TYPE, type)
                .claim(CLAIM_TOKEN_ID, tokenId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    private Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidTokenException("Token JWT invalide ou expire.", exception);
        }
    }

    private void validateType(Claims claims, String expectedType) {
        String actualType = claims.get(CLAIM_TYPE, String.class);
        if (!expectedType.equals(actualType)) {
            throw new InvalidTokenException("Type de token inattendu.");
        }
    }

    private DemoUserPrincipal toPrincipal(Claims claims) {
        return new DemoUserPrincipal(
                UUID.fromString(claims.get(CLAIM_USER_ID, String.class)),
                claims.getSubject(),
                "",
                AppRole.valueOf(claims.get(CLAIM_ROLE, String.class))
        );
    }

    public record ParsedRefreshToken(
            UUID tokenId,
            DemoUserPrincipal principal,
            Instant expiresAt
    ) {
    }
}
