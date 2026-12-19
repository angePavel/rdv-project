package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.domain.exception.BusinessException;
import com.example.rdv.infrastructure.adapter.in.rest.mapper.RestMapper;
import com.example.rdv.infrastructure.security.AppRole;
import com.example.rdv.infrastructure.security.DemoUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AppointmentController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({RestMapper.class, GlobalExceptionHandler.class})
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManageAppointmentsUseCase manageAppointmentsUseCase;

    @Test
    void shouldReturnConflictWhenBusinessRuleFails() throws Exception {
        DemoUserPrincipal principal = new DemoUserPrincipal(
                UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                "patient1",
                "ignored",
                AppRole.PATIENT
        );
        when(manageAppointmentsUseCase.book(any())).thenThrow(new BusinessException("Le professionnel est indisponible sur ce creneau."));

        mockMvc.perform(post("/api/v1/appointments")
                        .with(authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "professionalId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                                  "startsAt": "2099-01-01T10:00:00",
                                  "endsAt": "2099-01-01T10:30:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business rule violation"))
                .andExpect(jsonPath("$.detail").value("Le professionnel est indisponible sur ce creneau."));
    }
}
