package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.infrastructure.adapter.in.rest.dto.AppointmentResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.BookAppointmentRequest;
import com.example.rdv.infrastructure.adapter.in.rest.dto.RescheduleAppointmentRequest;
import com.example.rdv.infrastructure.adapter.in.rest.mapper.RestMapper;
import com.example.rdv.infrastructure.security.AppRole;
import com.example.rdv.infrastructure.security.DemoUserPrincipal;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private static final Logger log = LoggerFactory.getLogger(AppointmentController.class);

    private final ManageAppointmentsUseCase manageAppointmentsUseCase;
    private final RestMapper restMapper;

    public AppointmentController(ManageAppointmentsUseCase manageAppointmentsUseCase, RestMapper restMapper) {
        this.manageAppointmentsUseCase = manageAppointmentsUseCase;
        this.restMapper = restMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@AuthenticationPrincipal DemoUserPrincipal principal,
                                    @Valid @RequestBody BookAppointmentRequest request) {
        UUID patientId = resolvePatientId(principal, request.patientId());
        log.info("HTTP POST /api/v1/appointments actor={} role={} patientId={} professionalId={} startsAt={} endsAt={}",
                principal.getUsername(), principal.role(), patientId, request.professionalId(), request.startsAt(), request.endsAt());
        return restMapper.toResponse(manageAppointmentsUseCase.book(restMapper.toCommand(request, patientId)));
    }

    @DeleteMapping("/{appointmentId}")
    public AppointmentResponse cancel(@AuthenticationPrincipal DemoUserPrincipal principal,
                                      @PathVariable UUID appointmentId) {
        log.info("HTTP DELETE /api/v1/appointments/{} actor={} role={}", appointmentId, principal.getUsername(), principal.role());
        return restMapper.toResponse(manageAppointmentsUseCase.cancel(
                restMapper.toCancelCommand(appointmentId, principal.userId(), isAdmin(principal))
        ));
    }

    @PutMapping("/{appointmentId}/reschedule")
    public AppointmentResponse reschedule(@AuthenticationPrincipal DemoUserPrincipal principal,
                                          @PathVariable UUID appointmentId,
                                          @Valid @RequestBody RescheduleAppointmentRequest request) {
        log.info("HTTP PUT /api/v1/appointments/{}/reschedule actor={} role={} startsAt={} endsAt={}",
                appointmentId, principal.getUsername(), principal.role(), request.startsAt(), request.endsAt());
        return restMapper.toResponse(manageAppointmentsUseCase.reschedule(
                restMapper.toCommand(appointmentId, request, principal.userId(), isAdmin(principal))
        ));
    }

    private UUID resolvePatientId(DemoUserPrincipal principal, UUID requestedPatientId) {
        if (isAdmin(principal)) {
            if (requestedPatientId == null) {
                throw new AccessDeniedException("Un administrateur doit fournir le patientId cible.");
            }
            return requestedPatientId;
        }
        if (requestedPatientId != null && !requestedPatientId.equals(principal.userId())) {
            throw new AccessDeniedException("Vous ne pouvez pas reserver un rendez-vous pour un autre patient.");
        }
        return principal.userId();
    }

    private boolean isAdmin(DemoUserPrincipal principal) {
        return principal.role() == AppRole.ADMIN;
    }
}
