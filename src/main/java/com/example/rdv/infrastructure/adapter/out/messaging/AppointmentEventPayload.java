package com.example.rdv.infrastructure.adapter.out.messaging;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentEventPayload(
        UUID appointmentId,
        UUID patientId,
        UUID professionalId,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        String status,
        String eventType
) {
}
