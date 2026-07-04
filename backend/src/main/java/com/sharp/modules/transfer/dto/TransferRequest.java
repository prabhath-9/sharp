package com.sharp.modules.transfer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransferRequest(
        @NotNull Long admissionId,
        @NotNull Long toBedId,
        @Size(max = 255) String reason
) {}
