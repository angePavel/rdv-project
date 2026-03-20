package com.example.rdv.application.port.out;

import com.example.rdv.domain.model.Appointment;

public interface AppointmentEventPublisher {

    void publishCreated(Appointment appointment);

    void publishCancelled(Appointment appointment);

    void publishRescheduled(Appointment appointment);
}
