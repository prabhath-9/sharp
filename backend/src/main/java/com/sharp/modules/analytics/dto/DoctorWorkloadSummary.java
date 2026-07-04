package com.sharp.modules.analytics.dto;

import com.sharp.modules.doctor.DoctorAvailability;

public record DoctorWorkloadSummary(
        Long doctorId,
        String fullName,
        String departmentName,
        DoctorAvailability availability,
        int todayLoad,
        int maxDailyPatients,
        double loadPercent
) {}
