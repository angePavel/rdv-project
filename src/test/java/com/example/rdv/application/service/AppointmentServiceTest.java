package com.example.rdv.application.service;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.application.port.out.AppointmentEventPublisher;
import com.example.rdv.application.port.out.AppointmentRepositoryPort;
import com.example.rdv.application.port.out.ProfessionalQueryPort;
import com.example.rdv.domain.exception.BusinessException;
import com.example.rdv.domain.model.Appointment;
import com.example.rdv.domain.model.AppointmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepositoryPort appointmentRepositoryPort;

    @Mock
    private ProfessionalQueryPort professionalQueryPort;

    @Mock
    private AppointmentEventPublisher appointmentEventPublisher;

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        appointmentService = new AppointmentService(appointmentRepositoryPort, professionalQueryPort, appointmentEventPublisher);
    }

    @Test
    void shouldBookAppointmentWhenSlotIsAvailable() {
        UUID patientId = UUID.randomUUID();
        UUID professionalId = UUID.randomUUID();
        LocalDateTime startsAt = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime endsAt = startsAt.plusMinutes(30);
        ManageAppointmentsUseCase.BookAppointmentCommand command = new ManageAppointmentsUseCase.BookAppointmentCommand(patientId, professionalId, startsAt, endsAt);

        when(professionalQueryPort.existsById(professionalId)).thenReturn(true);
        when(appointmentRepositoryPort.findProfessionalAppointmentsBetween(professionalId, startsAt, endsAt)).thenReturn(List.of());
        when(appointmentRepositoryPort.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Appointment result = appointmentService.book(command);

        assertThat(result.patientId()).isEqualTo(patientId);
        assertThat(result.professionalId()).isEqualTo(professionalId);
        assertThat(result.status()).isEqualTo(AppointmentStatus.SCHEDULED);
        verify(appointmentEventPublisher).publishCreated(result);
    }

    @Test
    void shouldRejectBookingWhenSlotOverlaps() {
        UUID professionalId = UUID.randomUUID();
        LocalDateTime startsAt = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime endsAt = startsAt.plusMinutes(30);
        Appointment existing = new Appointment(UUID.randomUUID(), UUID.randomUUID(), professionalId, startsAt.minusMinutes(10), endsAt.plusMinutes(10), AppointmentStatus.SCHEDULED);

        when(professionalQueryPort.existsById(professionalId)).thenReturn(true);
        when(appointmentRepositoryPort.findProfessionalAppointmentsBetween(professionalId, startsAt, endsAt)).thenReturn(List.of(existing));

        assertThatThrownBy(() -> appointmentService.book(new ManageAppointmentsUseCase.BookAppointmentCommand(UUID.randomUUID(), professionalId, startsAt, endsAt)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("indisponible");

        verify(appointmentRepositoryPort, never()).save(any());
        verify(appointmentEventPublisher, never()).publishCreated(any());
    }

    @Test
    void shouldCancelAppointmentWhenActorOwnsIt() {
        UUID appointmentId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        Appointment existing = new Appointment(
                appointmentId,
                patientId,
                UUID.randomUUID(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusMinutes(30),
                AppointmentStatus.SCHEDULED
        );

        when(appointmentRepositoryPort.findById(appointmentId)).thenReturn(Optional.of(existing));
        when(appointmentRepositoryPort.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Appointment cancelled = appointmentService.cancel(new ManageAppointmentsUseCase.CancelAppointmentCommand(appointmentId, patientId, false));

        assertThat(cancelled.status()).isEqualTo(AppointmentStatus.CANCELLED);
        verify(appointmentEventPublisher).publishCancelled(cancelled);
    }

    @Test
    void shouldRejectCancelWhenActorDoesNotOwnAppointment() {
        UUID appointmentId = UUID.randomUUID();
        Appointment existing = new Appointment(
                appointmentId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusMinutes(30),
                AppointmentStatus.SCHEDULED
        );

        when(appointmentRepositoryPort.findById(appointmentId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> appointmentService.cancel(new ManageAppointmentsUseCase.CancelAppointmentCommand(appointmentId, UUID.randomUUID(), false)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("autre patient");

        verify(appointmentRepositoryPort, never()).save(any());
        verify(appointmentEventPublisher, never()).publishCancelled(any());
    }
}
