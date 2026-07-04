package com.sharp.modules.audit.dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        Long userId,
        String username,
        String action,
        String entityType,
        Long entityId,
        String details,
        String ipAddress,
        LocalDateTime timestamp
) {}
