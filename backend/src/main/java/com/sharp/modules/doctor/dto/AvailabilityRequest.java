package com.sharp.modules.doctor.dto;

import com.sharp.modules.doctor.DoctorAvailability;
import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(
        @NotNull DoctorAvailability availability
) {}
