package com.example.rdv.application.service;

import com.example.rdv.application.port.in.SearchProfessionalsUseCase;
import com.example.rdv.application.port.out.ProfessionalQueryPort;
import com.example.rdv.domain.exception.BusinessException;
import com.example.rdv.domain.model.PageResult;
import com.example.rdv.domain.model.Professional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProfessionalSearchService implements SearchProfessionalsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProfessionalSearchService.class);

    private final ProfessionalQueryPort professionalQueryPort;

    public ProfessionalSearchService(ProfessionalQueryPort professionalQueryPort) {
        this.professionalQueryPort = professionalQueryPort;
    }

    @Override
    public PageResult<Professional> search(SearchProfessionalsQuery query) {
        log.info("Searching professionals latitude={} longitude={} radiusKm={} specialty={} page={} size={}",
                query.latitude(), query.longitude(), query.radiusKm(), query.specialty(), query.page(), query.size());
        if (query.radiusKm() <= 0 || query.radiusKm() > 100) {
            throw new BusinessException("Le rayon de recherche doit etre compris entre 1 et 100 km.");
        }
        if (query.page() < 0 || query.size() <= 0 || query.size() > 50) {
            throw new BusinessException("Les parametres de pagination sont invalides.");
        }
        PageResult<Professional> result = professionalQueryPort.searchNearby(
                query.latitude(),
                query.longitude(),
                query.radiusKm(),
                query.specialty(),
                query.page(),
                query.size()
        );
        log.info("Professional search completed totalElements={} totalPages={} returned={}",
                result.totalElements(), result.totalPages(), result.content().size());
        return result;
    }
}
