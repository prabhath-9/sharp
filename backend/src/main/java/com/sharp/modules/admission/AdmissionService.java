package com.sharp.modules.admission;

import com.sharp.modules.admission.dto.AdmissionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdmissionService {

    Page<AdmissionResponse> list(AdmissionStatus status, Long patientId, Pageable pageable);

    AdmissionResponse get(Long id);

    /** Discharges the admission and frees its bed. */
    AdmissionResponse discharge(Long id);
}
