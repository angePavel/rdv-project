package com.example.rdv.domain.model;

import java.util.UUID;

public record Professional(
        UUID id,
        String firstName,
        String lastName,
        Specialty specialty,
        String city,
        String address,
        GeoLocation location
) {
}
