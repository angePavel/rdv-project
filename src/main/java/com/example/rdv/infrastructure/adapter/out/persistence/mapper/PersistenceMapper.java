package com.example.rdv.infrastructure.adapter.out.persistence.mapper;

import com.example.rdv.domain.model.Appointment;
import com.example.rdv.domain.model.GeoLocation;
import com.example.rdv.domain.model.Professional;
import com.example.rdv.infrastructure.adapter.out.persistence.entity.AppointmentEntity;
import com.example.rdv.infrastructure.adapter.out.persistence.entity.ProfessionalEntity;
import org.springframework.stereotype.Component;

@Component
public class PersistenceMapper {

    public Professional toDomain(ProfessionalEntity entity) {
        return new Professional(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getSpecialty(),
                entity.getCity(),
                entity.getAddress(),
                new GeoLocation(entity.getLatitude(), entity.getLongitude())
        );
    }

    public Appointment toDomain(AppointmentEntity entity) {
        return new Appointment(
                entity.getId(),
                entity.getPatientId(),
                entity.getProfessionalId(),
                entity.getStartsAt(),
                entity.getEndsAt(),
                entity.getStatus()
        );
    }

    public AppointmentEntity toEntity(Appointment appointment) {
        AppointmentEntity entity = new AppointmentEntity();
        entity.setId(appointment.id());
        entity.setPatientId(appointment.patientId());
        entity.setProfessionalId(appointment.professionalId());
        entity.setStartsAt(appointment.startsAt());
        entity.setEndsAt(appointment.endsAt());
        entity.setStatus(appointment.status());
        return entity;
    }
}
