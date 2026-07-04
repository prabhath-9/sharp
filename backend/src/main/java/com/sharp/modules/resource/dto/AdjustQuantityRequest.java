package com.sharp.modules.resource.dto;

import jakarta.validation.constraints.NotNull;

/** {@code delta} is negative to consume, positive to restock. */
public record AdjustQuantityRequest(
        @NotNull Integer delta
) {}
