package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.infrastructure.security.DemoUserPrincipal;
import com.example.rdv.infrastructure.security.JwtService;
import com.example.rdv.infrastructure.security.RefreshTokenService;
import com.example.rdv.infrastructure.security.SecurityProperties;
import com.example.rdv.infrastructure.security.dto.CurrentUserResponse;
import com.example.rdv.infrastructure.security.dto.LoginRequest;
import com.example.rdv.infrastructure.security.dto.LogoutRequest;
import com.example.rdv.infrastructure.security.dto.RefreshTokenRequest;
import com.example.rdv.infrastructure.security.dto.TokenPairResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final SecurityProperties securityProperties;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          RefreshTokenService refreshTokenService,
                          SecurityProperties securityProperties) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.securityProperties = securityProperties;
    }

    @PostMapping("/login")
    public TokenPairResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt username={}", request.username());
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        DemoUserPrincipal principal = (DemoUserPrincipal) authentication.getPrincipal();
        TokenPairResponse response = issueTokens(principal);
        log.info("Login succeeded username={} role={}", principal.getUsername(), principal.role());
        return response;
    }

    @PostMapping("/refresh")
    public TokenPairResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        JwtService.ParsedRefreshToken parsed = jwtService.parseRefreshToken(request.refreshToken());
        refreshTokenService.validate(parsed.tokenId(), parsed.principal());
        UUID newTokenId = refreshTokenService.rotate(
                parsed.tokenId(),
                parsed.principal(),
                Instant.now().plus(securityProperties.getRefreshTokenExpirationMinutes(), ChronoUnit.MINUTES)
        );
        log.info("Refresh token rotation username={} tokenId={}", parsed.principal().getUsername(), newTokenId);
        return new TokenPairResponse(
                jwtService.generateAccessToken(parsed.principal()),
                jwtService.generateRefreshToken(parsed.principal(), newTokenId),
                "Bearer",
                securityProperties.getJwtExpirationMinutes(),
                securityProperties.getRefreshTokenExpirationMinutes(),
                parsed.principal().userId(),
                parsed.principal().getUsername(),
                parsed.principal().role().name()
        );
    }

    @PostMapping("/logout")
    public void logout(@AuthenticationPrincipal DemoUserPrincipal principal,
                       @Valid @RequestBody LogoutRequest request) {
        JwtService.ParsedRefreshToken parsed = jwtService.parseRefreshToken(request.refreshToken());
        refreshTokenService.validate(parsed.tokenId(), parsed.principal());
        if (!parsed.principal().userId().equals(principal.userId())) {
            throw new IllegalArgumentException("Refresh token does not belong to the authenticated user.");
        }
        refreshTokenService.revoke(parsed.tokenId());
        log.info("Logout succeeded username={} tokenId={}", principal.getUsername(), parsed.tokenId());
    }

    @GetMapping("/me")
    public CurrentUserResponse me(@AuthenticationPrincipal DemoUserPrincipal principal) {
        return new CurrentUserResponse(principal.userId(), principal.getUsername(), principal.role().name());
    }

    private TokenPairResponse issueTokens(DemoUserPrincipal principal) {
        Instant refreshExpiration = Instant.now().plus(securityProperties.getRefreshTokenExpirationMinutes(), ChronoUnit.MINUTES);
        UUID refreshTokenId = refreshTokenService.register(principal, refreshExpiration);
        return new TokenPairResponse(
                jwtService.generateAccessToken(principal),
                jwtService.generateRefreshToken(principal, refreshTokenId),
                "Bearer",
                securityProperties.getJwtExpirationMinutes(),
                securityProperties.getRefreshTokenExpirationMinutes(),
                principal.userId(),
                principal.getUsername(),
                principal.role().name()
        );
    }
}
