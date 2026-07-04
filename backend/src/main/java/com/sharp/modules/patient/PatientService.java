package com.sharp.modules.patient;

import com.sharp.modules.patient.dto.PatientRequest;
import com.sharp.modules.patient.dto.PatientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PatientService {

    Page<PatientResponse> list(String search, Gender gender, Boolean active, Pageable pageable);

    PatientResponse get(Long id);

    PatientResponse create(PatientRequest request);

    PatientResponse update(Long id, PatientRequest request);

    /** Soft-deactivate (keeps history). */
    void deactivate(Long id);
}
