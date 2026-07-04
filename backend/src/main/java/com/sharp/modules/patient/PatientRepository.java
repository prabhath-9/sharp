package com.sharp.modules.patient;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PatientRepository
        extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

    long countByActiveTrue();

    long countByGender(Gender gender);

    List<Patient> findTop5ByOrderByCreatedAtDesc();

    List<Patient> findByCreatedAtAfter(LocalDateTime after);
}
