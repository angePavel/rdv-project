package com.example.rdv.infrastructure.adapter.in.rest.dto;

import com.example.rdv.domain.model.Specialty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SearchProfessionalRequest(
        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") double latitude,
        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") double longitude,
        @DecimalMin(value = "1.0") @DecimalMax(value = "100.0") double radiusKm,
        Specialty specialty,
        @Min(0) int page,
        @Min(1) @Max(50) int size
) {
}
