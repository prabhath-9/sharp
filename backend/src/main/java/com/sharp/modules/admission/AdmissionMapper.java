package com.sharp.modules.admission;

import com.sharp.modules.admission.dto.AdmissionResponse;
import org.springframework.stereotype.Component;

/** Plain mapper (not MapStruct): several fields are conditionally null (bed/doctor optional). */
@Component
public class AdmissionMapper {

    public AdmissionResponse toResponse(Admission a) {
        return new AdmissionResponse(
                a.getId(),
                a.getPatient().getId(),
                a.getPatient().getFullName(),
                a.getPatient().getMrn(),
                a.getDepartment().getId(),
                a.getDepartment().getName(),
                a.getBed() != null ? a.getBed().getId() : null,
                a.getBed() != null ? a.getBed().getBedNumber() : null,
                a.getAttendingDoctor() != null ? a.getAttendingDoctor().getId() : null,
                a.getAttendingDoctor() != null ? a.getAttendingDoctor().getFullName() : null,
                a.getStatus(),
                a.getAdmittedAt(),
                a.getDischargedAt());
    }
}
