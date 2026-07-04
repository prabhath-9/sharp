package com.sharp.modules.analytics.dto;

import java.util.List;

/**
 * Live operational snapshot. Bed occupancy, emergency and resource metrics join
 * this DTO once their modules land (Slices 4/5/7) — until then this reflects
 * exactly what the platform already tracks: patients, doctors, departments.
 */
public record DashboardOverview(
        long totalPatients,
        long activePatients,
        long totalDoctors,
        long availableDoctors,
        long busyDoctors,
        long onLeaveDoctors,
        long offDutyDoctors,
        long totalDepartments,
        List<DepartmentLoad> doctorsByDepartment,
        List<GenderCount> patientsByGender,
        List<PatientTrendPoint> newPatientTrend,
        List<RecentPatient> recentPatients
) {}
