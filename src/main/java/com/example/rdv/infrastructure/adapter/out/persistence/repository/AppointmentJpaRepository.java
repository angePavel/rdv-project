package com.example.rdv.infrastructure.adapter.out.persistence.repository;

import com.example.rdv.infrastructure.adapter.out.persistence.entity.AppointmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentJpaRepository extends JpaRepository<AppointmentEntity, UUID> {

    @Query("""
            select a from AppointmentEntity a
            where a.professionalId = :professionalId
              and a.startsAt < :endsAt
              and a.endsAt > :startsAt
            """)
    List<AppointmentEntity> findOverlappingAppointments(@Param("professionalId") UUID professionalId,
                                                        @Param("startsAt") LocalDateTime startsAt,
                                                        @Param("endsAt") LocalDateTime endsAt);
}
