package com.sharp.modules.appointment.dto;

import com.sharp.modules.appointment.AppointmentStatus;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        Long departmentId,
        String departmentName,
        LocalDateTime scheduledAt,
        AppointmentStatus status,
        String reason,
        LocalDateTime createdAt
) {}
