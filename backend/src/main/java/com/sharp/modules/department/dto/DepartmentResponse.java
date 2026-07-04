package com.sharp.modules.department.dto;

import java.time.LocalDateTime;

public record DepartmentResponse(
        Long id,
        String name,
        String code,
        String description,
        Integer floor,
        Integer capacity,
        Long headDoctorId,
        long doctorCount,
        LocalDateTime createdAt
) {}
