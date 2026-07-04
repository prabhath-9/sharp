package com.sharp.modules.analytics.dto;

import com.sharp.modules.resource.ResourceType;

public record ResourceUtilization(
        ResourceType type,
        int totalQuantity,
        int availableQuantity,
        double utilizationPercent
) {}
