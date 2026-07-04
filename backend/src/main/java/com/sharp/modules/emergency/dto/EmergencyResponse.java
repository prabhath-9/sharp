package com.sharp.modules.emergency.dto;

import com.sharp.modules.emergency.EmergencyStatus;
import com.sharp.modules.emergency.Severity;
import java.time.LocalDateTime;

public record EmergencyResponse(
        Long id,
        Long patientId,
        String patientName,
        String mrn,
        Severity severity,
        String emergencyType,
        Integer ageSnapshot,
        double priorityScore,
        EmergencyStatus status,
        Long assignedDoctorId,
        String assignedDoctorName,
        LocalDateTime arrivalTime,
        LocalDateTime resolvedAt,
        long waitingMinutes
) {}
