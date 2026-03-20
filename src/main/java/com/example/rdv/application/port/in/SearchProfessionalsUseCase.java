package com.example.rdv.application.port.in;

import com.example.rdv.domain.model.PageResult;
import com.example.rdv.domain.model.Professional;
import com.example.rdv.domain.model.Specialty;

public interface SearchProfessionalsUseCase {

    PageResult<Professional> search(SearchProfessionalsQuery query);

    record SearchProfessionalsQuery(
            double latitude,
            double longitude,
            double radiusKm,
            Specialty specialty,
            int page,
            int size
    ) {
    }
}
