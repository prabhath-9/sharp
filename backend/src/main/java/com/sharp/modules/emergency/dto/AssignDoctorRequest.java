package com.sharp.modules.emergency.dto;

import jakarta.validation.constraints.NotNull;

public record AssignDoctorRequest(
        @NotNull Long doctorId
) {}
