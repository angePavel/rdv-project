package com.example.rdv.application.service;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.application.port.out.AppointmentEventPublisher;
import com.example.rdv.application.port.out.AppointmentRepositoryPort;
import com.example.rdv.application.port.out.ProfessionalQueryPort;
import com.example.rdv.domain.exception.BusinessException;
import com.example.rdv.domain.exception.NotFoundException;
import com.example.rdv.domain.model.Appointment;
import com.example.rdv.domain.model.AppointmentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService implements ManageAppointmentsUseCase {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepositoryPort appointmentRepositoryPort;
    private final ProfessionalQueryPort professionalQueryPort;
    private final AppointmentEventPublisher appointmentEventPublisher;

    public AppointmentService(AppointmentRepositoryPort appointmentRepositoryPort,
                              ProfessionalQueryPort professionalQueryPort,
                              AppointmentEventPublisher appointmentEventPublisher) {
        this.appointmentRepositoryPort = appointmentRepositoryPort;
        this.professionalQueryPort = professionalQueryPort;
        this.appointmentEventPublisher = appointmentEventPublisher;
    }

    @Override
    public Appointment book(BookAppointmentCommand command) {
        log.info("Booking appointment for patientId={} professionalId={} startsAt={} endsAt={}",
                command.patientId(), command.professionalId(), command.startsAt(), command.endsAt());
        validateProfessionalExists(command.professionalId());
        assertNoOverlap(null, command.professionalId(), command.startsAt(), command.endsAt());

        Appointment appointment = new Appointment(
                UUID.randomUUID(),
                command.patientId(),
                command.professionalId(),
                command.startsAt(),
                command.endsAt(),
                AppointmentStatus.SCHEDULED
        );
        Appointment saved = appointmentRepositoryPort.save(appointment);
        log.info("Appointment booked successfully appointmentId={} professionalId={}", saved.id(), saved.professionalId());
        appointmentEventPublisher.publishCreated(saved);
        return saved;
    }

    @Override
    public Appointment cancel(CancelAppointmentCommand command) {
        log.info("Cancelling appointment appointmentId={} actorId={} admin={}", command.appointmentId(), command.actorId(), command.admin());
        Appointment appointment = getById(command.appointmentId());
        assertCanManageAppointment(command.actorId(), command.admin(), appointment);
        Appointment cancelled = appointment.cancel();
        Appointment saved = appointmentRepositoryPort.save(cancelled);
        log.info("Appointment cancelled appointmentId={}", saved.id());
        appointmentEventPublisher.publishCancelled(saved);
        return saved;
    }

    @Override
    public Appointment reschedule(RescheduleAppointmentCommand command) {
        log.info("Rescheduling appointment appointmentId={} actorId={} admin={} newStartsAt={} newEndsAt={}",
                command.appointmentId(), command.actorId(), command.admin(), command.startsAt(), command.endsAt());
        Appointment existing = getById(command.appointmentId());
        assertCanManageAppointment(command.actorId(), command.admin(), existing);
        assertNoOverlap(existing.id(), existing.professionalId(), command.startsAt(), command.endsAt());
        Appointment rescheduled = existing.reschedule(command.startsAt(), command.endsAt());
        Appointment saved = appointmentRepositoryPort.save(rescheduled);
        log.info("Appointment rescheduled appointmentId={} professionalId={} startsAt={} endsAt={}",
                saved.id(), saved.professionalId(), saved.startsAt(), saved.endsAt());
        appointmentEventPublisher.publishRescheduled(saved);
        return saved;
    }

    private Appointment getById(UUID appointmentId) {
        log.debug("Loading appointment appointmentId={}", appointmentId);
        return appointmentRepositoryPort.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Rendez-vous introuvable: " + appointmentId));
    }

    private void validateProfessionalExists(UUID professionalId) {
        log.debug("Checking professional existence professionalId={}", professionalId);
        if (!professionalQueryPort.existsById(professionalId)) {
            log.warn("Professional not found professionalId={}", professionalId);
            throw new NotFoundException("Professionnel de sante introuvable: " + professionalId);
        }
    }

    private void assertCanManageAppointment(UUID actorId, boolean admin, Appointment appointment) {
        if (admin) {
            return;
        }
        if (!appointment.patientId().equals(actorId)) {
            log.warn("Unauthorized appointment access actorId={} appointmentId={} ownerId={}", actorId, appointment.id(), appointment.patientId());
            throw new AccessDeniedException("Vous ne pouvez pas modifier le rendez-vous d'un autre patient.");
        }
    }

    private void assertNoOverlap(UUID appointmentIdToIgnore, UUID professionalId, LocalDateTime startsAt, LocalDateTime endsAt) {
        log.debug("Checking slot overlap professionalId={} startsAt={} endsAt={} ignoredAppointmentId={}",
                professionalId, startsAt, endsAt, appointmentIdToIgnore);
        List<Appointment> appointments = appointmentRepositoryPort.findProfessionalAppointmentsBetween(professionalId, startsAt, endsAt);
        boolean overlap = appointments.stream()
                .filter(appointment -> appointment.status() == AppointmentStatus.SCHEDULED)
                .filter(appointment -> appointmentIdToIgnore == null || !appointment.id().equals(appointmentIdToIgnore))
                .anyMatch(appointment -> startsAt.isBefore(appointment.endsAt()) && endsAt.isAfter(appointment.startsAt()));
        if (overlap) {
            log.warn("Slot overlap detected professionalId={} startsAt={} endsAt={}", professionalId, startsAt, endsAt);
            throw new BusinessException("Le professionnel est indisponible sur ce creneau.");
        }
    }
}
