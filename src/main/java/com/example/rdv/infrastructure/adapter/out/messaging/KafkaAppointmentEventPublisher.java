package com.example.rdv.infrastructure.adapter.out.messaging;

import com.example.rdv.application.port.out.AppointmentEventPublisher;
import com.example.rdv.domain.model.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaAppointmentEventPublisher implements AppointmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaAppointmentEventPublisher.class);

    private final KafkaTemplate<String, AppointmentEventPayload> kafkaTemplate;
    private final String topic;

    public KafkaAppointmentEventPublisher(KafkaTemplate<String, AppointmentEventPayload> kafkaTemplate,
                                          @Value("${app.kafka.topics.appointments}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publishCreated(Appointment appointment) {
        publish(appointment, "APPOINTMENT_CREATED");
    }

    @Override
    public void publishCancelled(Appointment appointment) {
        publish(appointment, "APPOINTMENT_CANCELLED");
    }

    @Override
    public void publishRescheduled(Appointment appointment) {
        publish(appointment, "APPOINTMENT_RESCHEDULED");
    }

    private void publish(Appointment appointment, String eventType) {
        AppointmentEventPayload payload = new AppointmentEventPayload(
                appointment.id(),
                appointment.patientId(),
                appointment.professionalId(),
                appointment.startsAt(),
                appointment.endsAt(),
                appointment.status().name(),
                eventType
        );
        log.info("Publishing Kafka event topic={} eventType={} appointmentId={}", topic, eventType, appointment.id());
        kafkaTemplate.send(topic, appointment.id().toString(), payload)
                .whenComplete((result, throwable) -> {
                    if (throwable != null) {
                        log.error("Kafka publish failed topic={} appointmentId={}", topic, appointment.id(), throwable);
                    } else if (result != null) {
                        log.debug("Kafka publish acknowledged topic={} partition={} offset={} appointmentId={}",
                                topic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                appointment.id());
                    }
                });
    }
}
