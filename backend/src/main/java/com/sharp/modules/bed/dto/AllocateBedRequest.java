package com.sharp.modules.bed.dto;

import com.sharp.modules.bed.BedType;
import jakarta.validation.constraints.NotNull;

/**
 * {@code bedType} and {@code preferredDepartmentId} are optional hints; when
 * omitted the allocator defaults to a {@link BedType#GENERAL} bed and searches
 * hospital-wide.
 */
public record AllocateBedRequest(
        @NotNull Long patientId,
        BedType bedType,
        Long preferredDepartmentId,
        Long attendingDoctorId
) {}
