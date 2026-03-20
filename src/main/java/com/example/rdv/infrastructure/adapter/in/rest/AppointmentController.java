package com.example.rdv.infrastructure.adapter.in.rest;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.infrastructure.adapter.in.rest.dto.AppointmentResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.BookAppointmentRequest;
import com.example.rdv.infrastructure.adapter.in.rest.dto.RescheduleAppointmentRequest;
import com.example.rdv.infrastructure.adapter.in.rest.mapper.RestMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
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
    public AppointmentResponse book(@Valid @RequestBody BookAppointmentRequest request) {
        log.info("HTTP POST /api/v1/appointments patientId={} professionalId={} startsAt={} endsAt={}",
                request.patientId(), request.professionalId(), request.startsAt(), request.endsAt());
        return restMapper.toResponse(manageAppointmentsUseCase.book(restMapper.toCommand(request)));
    }

    @DeleteMapping("/{appointmentId}")
    public AppointmentResponse cancel(@PathVariable UUID appointmentId) {
        log.info("HTTP DELETE /api/v1/appointments/{}", appointmentId);
        return restMapper.toResponse(manageAppointmentsUseCase.cancel(appointmentId));
    }

    @PutMapping("/{appointmentId}/reschedule")
    public AppointmentResponse reschedule(@PathVariable UUID appointmentId,
                                          @Valid @RequestBody RescheduleAppointmentRequest request) {
        log.info("HTTP PUT /api/v1/appointments/{}/reschedule startsAt={} endsAt={}",
                appointmentId, request.startsAt(), request.endsAt());
        return restMapper.toResponse(manageAppointmentsUseCase.reschedule(restMapper.toCommand(appointmentId, request)));
    }
}
