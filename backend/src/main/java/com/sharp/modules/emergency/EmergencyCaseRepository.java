package com.sharp.modules.emergency;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmergencyCaseRepository
        extends JpaRepository<EmergencyCase, Long>, JpaSpecificationExecutor<EmergencyCase> {

    List<EmergencyCase> findByStatus(EmergencyStatus status);

    long countByStatus(EmergencyStatus status);
}
