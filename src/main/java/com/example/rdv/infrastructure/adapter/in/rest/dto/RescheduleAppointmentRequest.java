package com.example.rdv.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RescheduleAppointmentRequest(
        @NotNull @Future LocalDateTime startsAt,
        @NotNull @Future LocalDateTime endsAt
) {
}
