package com.example.rdv.domain.model;

import com.example.rdv.domain.exception.BusinessException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public record Appointment(
        UUID id,
        UUID patientId,
        UUID professionalId,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        AppointmentStatus status
) {

    public Appointment {
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw new BusinessException("Le rendez-vous doit avoir une plage horaire valide.");
        }
        if (Duration.between(startsAt, endsAt).toMinutes() < 15) {
            throw new BusinessException("La duree minimum d'un rendez-vous est de 15 minutes.");
        }
    }

    public Appointment cancel() {
        if (status == AppointmentStatus.CANCELLED) {
            throw new BusinessException("Le rendez-vous est deja annule.");
        }
        return new Appointment(id, patientId, professionalId, startsAt, endsAt, AppointmentStatus.CANCELLED);
    }

    public Appointment reschedule(LocalDateTime newStart, LocalDateTime newEnd) {
        if (status == AppointmentStatus.CANCELLED) {
            throw new BusinessException("Un rendez-vous annule ne peut pas etre deplace.");
        }
        return new Appointment(id, patientId, professionalId, newStart, newEnd, AppointmentStatus.SCHEDULED);
    }
}
