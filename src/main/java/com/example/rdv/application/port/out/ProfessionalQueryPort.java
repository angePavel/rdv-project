package com.example.rdv.application.port.out;

import com.example.rdv.domain.model.PageResult;
import com.example.rdv.domain.model.Professional;
import com.example.rdv.domain.model.Specialty;

import java.util.UUID;

public interface ProfessionalQueryPort {

    PageResult<Professional> searchNearby(double latitude, double longitude, double radiusKm, Specialty specialty, int page, int size);

    boolean existsById(UUID professionalId);
}
