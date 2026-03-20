package com.example.rdv.infrastructure.adapter.in.rest.dto;

import com.example.rdv.domain.model.Specialty;

import java.util.UUID;

public record ProfessionalResponse(
        UUID id,
        String firstName,
        String lastName,
        Specialty specialty,
        String city,
        String address,
        double latitude,
        double longitude,
        double distanceKm
) {
}
