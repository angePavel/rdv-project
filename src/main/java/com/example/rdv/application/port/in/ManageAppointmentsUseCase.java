package com.example.rdv.application.port.in;

import com.example.rdv.domain.model.Appointment;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ManageAppointmentsUseCase {

    Appointment book(BookAppointmentCommand command);

    Appointment cancel(CancelAppointmentCommand command);

    Appointment reschedule(RescheduleAppointmentCommand command);

    record BookAppointmentCommand(
            UUID patientId,
            UUID professionalId,
            LocalDateTime startsAt,
            LocalDateTime endsAt
    ) {
    }

    record CancelAppointmentCommand(
            UUID appointmentId,
            UUID actorId,
            boolean admin
    ) {
    }

    record RescheduleAppointmentCommand(
            UUID appointmentId,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            UUID actorId,
            boolean admin
    ) {
    }
}
