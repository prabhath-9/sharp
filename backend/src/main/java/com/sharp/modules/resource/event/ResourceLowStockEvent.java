package com.sharp.modules.resource.event;

import com.sharp.modules.resource.ResourceStatus;

/** Published when a resource's stock crosses into a worse status than before. */
public record ResourceLowStockEvent(
        Long resourceId,
        String resourceName,
        int availableQuantity,
        ResourceStatus newStatus
) {}
