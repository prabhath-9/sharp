package com.sharp.modules.admission;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AdmissionRepository
        extends JpaRepository<Admission, Long>, JpaSpecificationExecutor<Admission> {

    Optional<Admission> findByBedIdAndStatus(Long bedId, AdmissionStatus status);

    Optional<Admission> findByPatientIdAndStatus(Long patientId, AdmissionStatus status);

    long countByStatus(AdmissionStatus status);

    List<Admission> findByAdmittedAtAfter(LocalDateTime after);

    List<Admission> findByDischargedAtAfter(LocalDateTime after);
}
