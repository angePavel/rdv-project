package com.example.rdv.infrastructure.adapter.out.persistence.repository;

import com.example.rdv.infrastructure.adapter.out.persistence.entity.ProfessionalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProfessionalJpaRepository extends JpaRepository<ProfessionalEntity, UUID> {
}
