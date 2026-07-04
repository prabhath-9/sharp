package com.sharp.modules.analytics.dto;

public record DepartmentLoadDetail(
        Long departmentId,
        String name,
        long doctorCount,
        long bedTotal,
        long bedOccupied,
        double occupancyPercent
) {}
