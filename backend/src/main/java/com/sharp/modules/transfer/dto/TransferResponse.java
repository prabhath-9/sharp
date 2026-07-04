package com.sharp.modules.transfer.dto;

import java.time.LocalDateTime;

public record TransferResponse(
        Long id,
        Long admissionId,
        String patientName,
        String fromDepartmentName,
        String toDepartmentName,
        String fromBedNumber,
        String toBedNumber,
        String reason,
        LocalDateTime transferredAt
) {}
