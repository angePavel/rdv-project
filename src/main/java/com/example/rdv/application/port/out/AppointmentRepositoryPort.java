package com.example.rdv.application.port.out;

import com.example.rdv.domain.model.Appointment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepositoryPort {

    Appointment save(Appointment appointment);

    Optional<Appointment> findById(UUID appointmentId);

    List<Appointment> findProfessionalAppointmentsBetween(UUID professionalId, LocalDateTime startsAt, LocalDateTime endsAt);
}
