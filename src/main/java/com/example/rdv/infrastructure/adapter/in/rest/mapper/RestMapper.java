package com.example.rdv.infrastructure.adapter.in.rest.mapper;

import com.example.rdv.application.port.in.ManageAppointmentsUseCase;
import com.example.rdv.application.port.in.SearchProfessionalsUseCase;
import com.example.rdv.domain.model.Appointment;
import com.example.rdv.domain.model.GeoLocation;
import com.example.rdv.domain.model.PageResult;
import com.example.rdv.domain.model.Professional;
import com.example.rdv.infrastructure.adapter.in.rest.dto.AppointmentResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.BookAppointmentRequest;
import com.example.rdv.infrastructure.adapter.in.rest.dto.PageResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.ProfessionalResponse;
import com.example.rdv.infrastructure.adapter.in.rest.dto.RescheduleAppointmentRequest;
import com.example.rdv.infrastructure.adapter.in.rest.dto.SearchProfessionalRequest;
import org.springframework.stereotype.Component;

@Component
public class RestMapper {

    public SearchProfessionalsUseCase.SearchProfessionalsQuery toQuery(SearchProfessionalRequest request) {
        return new SearchProfessionalsUseCase.SearchProfessionalsQuery(
                request.latitude(),
                request.longitude(),
                request.radiusKm(),
                request.specialty(),
                request.page(),
                request.size()
        );
    }

    public ManageAppointmentsUseCase.BookAppointmentCommand toCommand(BookAppointmentRequest request) {
        return new ManageAppointmentsUseCase.BookAppointmentCommand(
                request.patientId(),
                request.professionalId(),
                request.startsAt(),
                request.endsAt()
        );
    }

    public ManageAppointmentsUseCase.RescheduleAppointmentCommand toCommand(java.util.UUID appointmentId,
                                                                             RescheduleAppointmentRequest request) {
        return new ManageAppointmentsUseCase.RescheduleAppointmentCommand(appointmentId, request.startsAt(), request.endsAt());
    }

    public AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.id(),
                appointment.patientId(),
                appointment.professionalId(),
                appointment.startsAt(),
                appointment.endsAt(),
                appointment.status()
        );
    }

    public PageResponse<ProfessionalResponse> toPageResponse(PageResult<Professional> pageResult, GeoLocation origin) {
        return new PageResponse<>(
                pageResult.content().stream().map(professional -> toResponse(professional, origin)).toList(),
                new PageResponse.PageMetadata(
                        pageResult.page(),
                        pageResult.size(),
                        pageResult.totalElements(),
                        pageResult.totalPages(),
                        pageResult.first(),
                        pageResult.last()
                )
        );
    }

    private ProfessionalResponse toResponse(Professional professional, GeoLocation origin) {
        return new ProfessionalResponse(
                professional.id(),
                professional.firstName(),
                professional.lastName(),
                professional.specialty(),
                professional.city(),
                professional.address(),
                professional.location().latitude(),
                professional.location().longitude(),
                Math.round(professional.location().distanceTo(origin) * 100.0) / 100.0
        );
    }
}
