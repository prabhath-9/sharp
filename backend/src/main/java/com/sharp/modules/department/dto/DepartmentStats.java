package com.sharp.modules.department.dto;

public record DepartmentStats(
        Long departmentId,
        String name,
        String code,
        Integer capacity,
        long doctorCount,
        long availableDoctorCount
) {}
