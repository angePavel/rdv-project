package com.example.rdv.infrastructure.adapter.out.persistence;

import com.example.rdv.application.port.out.AppointmentRepositoryPort;
import com.example.rdv.domain.model.Appointment;
import com.example.rdv.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.rdv.infrastructure.adapter.out.persistence.repository.AppointmentJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AppointmentPersistenceAdapter implements AppointmentRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(AppointmentPersistenceAdapter.class);

    private final AppointmentJpaRepository appointmentJpaRepository;
    private final PersistenceMapper persistenceMapper;

    public AppointmentPersistenceAdapter(AppointmentJpaRepository appointmentJpaRepository,
                                         PersistenceMapper persistenceMapper) {
        this.appointmentJpaRepository = appointmentJpaRepository;
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public Appointment save(Appointment appointment) {
        log.debug("Saving appointment appointmentId={} professionalId={} status={}",
                appointment.id(), appointment.professionalId(), appointment.status());
        return persistenceMapper.toDomain(appointmentJpaRepository.save(persistenceMapper.toEntity(appointment)));
    }

    @Override
    public Optional<Appointment> findById(UUID appointmentId) {
        log.debug("Finding appointment by id appointmentId={}", appointmentId);
        return appointmentJpaRepository.findById(appointmentId).map(persistenceMapper::toDomain);
    }

    @Override
    public List<Appointment> findProfessionalAppointmentsBetween(UUID professionalId, LocalDateTime startsAt, LocalDateTime endsAt) {
        log.debug("Finding overlapping appointments professionalId={} startsAt={} endsAt={}", professionalId, startsAt, endsAt);
        return appointmentJpaRepository.findOverlappingAppointments(professionalId, startsAt, endsAt).stream()
                .map(persistenceMapper::toDomain)
                .toList();
    }
}
