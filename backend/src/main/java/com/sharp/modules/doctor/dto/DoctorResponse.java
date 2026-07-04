package com.sharp.modules.doctor.dto;

import com.sharp.modules.doctor.DoctorAvailability;
import java.time.LocalDateTime;

public record DoctorResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Long departmentId,
        String departmentName,
        String specialization,
        String licenseNo,
        DoctorAvailability availability,
        Integer maxDailyPatients,
        Long userId,
        LocalDateTime createdAt
) {}
