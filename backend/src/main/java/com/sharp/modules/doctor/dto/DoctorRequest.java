package com.sharp.modules.doctor.dto;

import com.sharp.modules.doctor.DoctorAvailability;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DoctorRequest(
        @NotBlank @Size(max = 120) String fullName,
        @Email @Size(max = 120) String email,
        @Size(max = 20) String phone,
        @NotNull Long departmentId,
        @NotBlank @Size(max = 100) String specialization,
        @NotBlank @Size(max = 50) String licenseNo,
        DoctorAvailability availability,
        @Min(1) Integer maxDailyPatients,
        Long userId
) {}
