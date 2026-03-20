package com.example.rdv.application.port.in;

import com.example.rdv.domain.model.Appointment;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ManageAppointmentsUseCase {

    Appointment book(BookAppointmentCommand command);

    Appointment cancel(UUID appointmentId);

    Appointment reschedule(RescheduleAppointmentCommand command);

    record BookAppointmentCommand(
            UUID patientId,
            UUID professionalId,
            LocalDateTime startsAt,
            LocalDateTime endsAt
    ) {
    }

    record RescheduleAppointmentCommand(
            UUID appointmentId,
            LocalDateTime startsAt,
            LocalDateTime endsAt
    ) {
    }
}
