package com.sharp.modules.emergency.dto;

import com.sharp.modules.emergency.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmergencyRegisterRequest(
        @NotNull Long patientId,
        @NotNull Severity severity,
        @NotBlank @Size(max = 80) String emergencyType
) {}
