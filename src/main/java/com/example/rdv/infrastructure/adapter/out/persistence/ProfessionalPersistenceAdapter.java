package com.example.rdv.infrastructure.adapter.out.persistence;

import com.example.rdv.application.port.out.ProfessionalQueryPort;
import com.example.rdv.domain.model.GeoLocation;
import com.example.rdv.domain.model.PageResult;
import com.example.rdv.domain.model.Professional;
import com.example.rdv.domain.model.Specialty;
import com.example.rdv.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.rdv.infrastructure.adapter.out.persistence.repository.ProfessionalJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
public class ProfessionalPersistenceAdapter implements ProfessionalQueryPort {

    private static final Logger log = LoggerFactory.getLogger(ProfessionalPersistenceAdapter.class);

    private final ProfessionalJpaRepository professionalJpaRepository;
    private final PersistenceMapper persistenceMapper;

    public ProfessionalPersistenceAdapter(ProfessionalJpaRepository professionalJpaRepository,
                                          PersistenceMapper persistenceMapper) {
        this.professionalJpaRepository = professionalJpaRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    @Cacheable(value = "nearby-professionals", key = "T(String).format('%s:%s:%s:%s:%s:%s', #latitude, #longitude, #radiusKm, #specialty, #page, #size)")
    public PageResult<Professional> searchNearby(double latitude, double longitude, double radiusKm, Specialty specialty, int page, int size) {
        log.debug("Searching nearby professionals from persistence latitude={} longitude={} radiusKm={} specialty={} page={} size={}",
                latitude, longitude, radiusKm, specialty, page, size);
        GeoLocation origin = new GeoLocation(latitude, longitude);
        List<Professional> filtered = professionalJpaRepository.findAll().stream()
                .map(persistenceMapper::toDomain)
                .filter(professional -> specialty == null || professional.specialty() == specialty)
                .filter(professional -> professional.location().distanceTo(origin) <= radiusKm)
                .sorted(Comparator.comparingDouble(professional -> professional.location().distanceTo(origin)))
                .toList();

        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());
        List<Professional> content = filtered.subList(fromIndex, toIndex);
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) filtered.size() / size);

        log.debug("Nearby professionals query result totalElements={} returned={} totalPages={}",
                filtered.size(), content.size(), totalPages);
        return new PageResult<>(
                content,
                page,
                size,
                filtered.size(),
                totalPages,
                page == 0,
                page >= Math.max(totalPages - 1, 0)
        );
    }

    @Override
    public boolean existsById(UUID professionalId) {
        log.debug("Checking professional existence in persistence professionalId={}", professionalId);
        return professionalJpaRepository.existsById(professionalId);
    }
}
