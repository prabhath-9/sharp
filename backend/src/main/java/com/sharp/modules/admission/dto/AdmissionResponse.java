package com.sharp.modules.admission.dto;

import com.sharp.modules.admission.AdmissionStatus;
import java.time.LocalDateTime;

public record AdmissionResponse(
        Long id,
        Long patientId,
        String patientName,
        String mrn,
        Long departmentId,
        String departmentName,
        Long bedId,
        String bedNumber,
        Long attendingDoctorId,
        String attendingDoctorName,
        AdmissionStatus status,
        LocalDateTime admittedAt,
        LocalDateTime dischargedAt
) {}
