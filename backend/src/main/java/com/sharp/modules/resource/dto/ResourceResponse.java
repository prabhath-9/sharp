package com.sharp.modules.resource.dto;

import com.sharp.modules.resource.ResourceStatus;
import com.sharp.modules.resource.ResourceType;
import java.time.LocalDateTime;

public record ResourceResponse(
        Long id,
        String name,
        ResourceType type,
        int totalQuantity,
        int availableQuantity,
        int lowStockThreshold,
        ResourceStatus status,
        LocalDateTime updatedAt
) {}
