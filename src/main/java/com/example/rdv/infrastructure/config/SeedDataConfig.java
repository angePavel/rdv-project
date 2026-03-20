package com.example.rdv.infrastructure.config;

import com.example.rdv.domain.model.Specialty;
import com.example.rdv.infrastructure.adapter.out.persistence.entity.ProfessionalEntity;
import com.example.rdv.infrastructure.adapter.out.persistence.repository.ProfessionalJpaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.UUID;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedProfessionals(ProfessionalJpaRepository professionalJpaRepository) {
        return args -> {
            if (professionalJpaRepository.count() > 0) {
                return;
            }

            professionalJpaRepository.saveAll(List.of(
                    professional(UUID.fromString("11111111-1111-1111-1111-111111111111"), "Marie", "Dupont", Specialty.GENERALIST, "Paris", "12 rue de Rivoli", 48.8566, 2.3522),
                    professional(UUID.fromString("22222222-2222-2222-2222-222222222222"), "Lucas", "Martin", Specialty.DENTIST, "Paris", "8 boulevard Saint-Germain", 48.8530, 2.3499),
                    professional(UUID.fromString("33333333-3333-3333-3333-333333333333"), "Sarah", "Bernard", Specialty.PHYSIOTHERAPIST, "Boulogne-Billancourt", "15 avenue Andre Morizet", 48.8352, 2.2411),
                    professional(UUID.fromString("44444444-4444-4444-4444-444444444444"), "Nadia", "Petit", Specialty.CARDIOLOGIST, "Issy-les-Moulineaux", "3 rue Ernest Renan", 48.8230, 2.2770),
                    professional(UUID.fromString("55555555-5555-5555-5555-555555555555"), "Yanis", "Robert", Specialty.PSYCHOLOGIST, "Montreuil", "21 rue de Paris", 48.8638, 2.4485)
            ));
        };
    }

    private ProfessionalEntity professional(UUID id, String firstName, String lastName, Specialty specialty, String city,
                                            String address, double latitude, double longitude) {
        ProfessionalEntity entity = new ProfessionalEntity();
        entity.setId(id);
        entity.setFirstName(firstName);
        entity.setLastName(lastName);
        entity.setSpecialty(specialty);
        entity.setCity(city);
        entity.setAddress(address);
        entity.setLatitude(latitude);
        entity.setLongitude(longitude);
        return entity;
    }
}
