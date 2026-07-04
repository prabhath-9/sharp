package com.sharp.modules.department.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 15) String code,
        @Size(max = 255) String description,
        Integer floor,
        @Min(0) Integer capacity,
        Long headDoctorId
) {}
