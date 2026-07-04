package com.sharp.modules.resource.dto;

import com.sharp.modules.resource.ResourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResourceRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull ResourceType type,
        @Min(0) int totalQuantity,
        @Min(0) int lowStockThreshold
) {}
