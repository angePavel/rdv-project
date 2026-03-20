package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.domain.exception.BusinessException;
import com.example.rdv.infrastructure.adapter.in.rest.mapper.RestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AppointmentController.class)
@Import({RestMapper.class, GlobalExceptionHandler.class})
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManageAppointmentsUseCase manageAppointmentsUseCase;

    @Test
    void shouldReturnConflictWhenBusinessRuleFails() throws Exception {
        when(manageAppointmentsUseCase.book(any())).thenThrow(new BusinessException("Le professionnel est indisponible sur ce creneau."));

        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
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
