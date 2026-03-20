package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.application.port.in.SearchProfessionalsUseCase;
import com.example.rdv.domain.model.GeoLocation;
import com.example.rdv.infrastructure.adapter.in.rest.dto.PageResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.ProfessionalResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.SearchProfessionalRequest;
import com.example.rdv.infrastructure.adapter.in.rest.mapper.RestMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/professionals")
public class ProfessionalController {

    private static final Logger log = LoggerFactory.getLogger(ProfessionalController.class);

    private final SearchProfessionalsUseCase searchProfessionalsUseCase;
    private final RestMapper restMapper;

    public ProfessionalController(SearchProfessionalsUseCase searchProfessionalsUseCase, RestMapper restMapper) {
        this.searchProfessionalsUseCase = searchProfessionalsUseCase;
        this.restMapper = restMapper;
    }

    @GetMapping
    public PageResponse<ProfessionalResponse> searchNearby(@Valid @ModelAttribute SearchProfessionalRequest request) {
        log.info("HTTP GET /api/v1/professionals latitude={} longitude={} radiusKm={} specialty={} page={} size={}",
                request.latitude(), request.longitude(), request.radiusKm(), request.specialty(), request.page(), request.size());
        return restMapper.toPageResponse(
                searchProfessionalsUseCase.search(restMapper.toQuery(request)),
                new GeoLocation(request.latitude(), request.longitude())
        );
    }
}
