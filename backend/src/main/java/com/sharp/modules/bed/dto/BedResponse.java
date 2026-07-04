package com.sharp.modules.bed.dto;

import com.sharp.modules.bed.BedStatus;
import com.sharp.modules.bed.BedType;
import java.time.LocalDateTime;

public record BedResponse(
        Long id,
        Long departmentId,
        String departmentName,
        String bedNumber,
        BedType bedType,
        BedStatus status,
        LocalDateTime updatedAt
) {}
