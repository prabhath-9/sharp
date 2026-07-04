package com.sharp.modules.doctor.dto;

import com.sharp.modules.doctor.DoctorAvailability;

/**
 * Doctor load snapshot. {@code currentLoad} is wired to today's appointment count
 * once the Appointments slice lands; for now it reflects capacity + availability.
 */
public record DoctorWorkload(
        Long doctorId,
        String fullName,
        DoctorAvailability availability,
        int maxDailyPatients,
        int currentLoad,
        double loadPercent
) {}
