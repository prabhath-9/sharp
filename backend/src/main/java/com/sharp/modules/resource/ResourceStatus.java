package com.sharp.modules.resource;

/** Ordered worst-to-best is OUT_OF_STOCK < LOW < AVAILABLE; always derived, never set directly. */
public enum ResourceStatus {
    AVAILABLE,
    LOW,
    OUT_OF_STOCK
}
