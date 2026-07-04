package com.sharp.modules.appointment.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotNull Long patientId,
        @NotNull Long doctorId,
        @NotNull Long departmentId,
        @NotNull @Future LocalDateTime scheduledAt,
        @Size(max = 255) String reason
) {}
