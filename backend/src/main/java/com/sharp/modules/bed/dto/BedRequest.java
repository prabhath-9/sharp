package com.sharp.modules.bed.dto;

import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.bed.BedType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BedRequest(
        @NotNull Long departmentId,
        @NotBlank @Size(max = 15) String bedNumber,
        @NotNull BedType bedType,
        BedStatus status
) {}
