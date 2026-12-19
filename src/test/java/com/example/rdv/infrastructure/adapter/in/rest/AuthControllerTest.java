package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.infrastructure.security.AppRole;
import com.example.rdv.infrastructure.security.DemoUserPrincipal;
import com.example.rdv.infrastructure.security.JwtService;
import com.example.rdv.infrastructure.security.RefreshTokenService;
import com.example.rdv.infrastructure.security.SecurityProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @MockBean
    private SecurityProperties securityProperties;

    @Test
    void shouldReturnJwtTokenPairOnSuccessfulLogin() throws Exception {
        DemoUserPrincipal principal = new DemoUserPrincipal(
                UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                "patient1",
                "ignored",
                AppRole.PATIENT
        );
        UUID refreshTokenId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(authenticationManager.authenticate(any())).thenReturn(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(securityProperties.getJwtExpirationMinutes()).thenReturn(15L);
        when(securityProperties.getRefreshTokenExpirationMinutes()).thenReturn(10080L);
        when(refreshTokenService.register(eq(principal), any(Instant.class))).thenReturn(refreshTokenId);
        when(jwtService.generateAccessToken(principal)).thenReturn("access-token");
        when(jwtService.generateRefreshToken(principal, refreshTokenId)).thenReturn("refresh-token");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "patient1",
                                  "password": "patient123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(jsonPath("$.username").value("patient1"));
    }

    @Test
    void shouldReturnCurrentAuthenticatedUser() throws Exception {
        DemoUserPrincipal principal = new DemoUserPrincipal(
                UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                "patient1",
                "ignored",
                AppRole.PATIENT
        );

        mockMvc.perform(get("/api/v1/auth/me")
                        .with(authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
                .andExpect(jsonPath("$.username").value("patient1"))
                .andExpect(jsonPath("$.role").value("PATIENT"));
    }
}
