package com.example.rdv.infrastructure.adapter.in.rest.dto;

import com.example.rdv.domain.model.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID patientId,
        UUID professionalId,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        AppointmentStatus status
) {
}
