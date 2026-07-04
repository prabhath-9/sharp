package com.sharp.modules.notification.dto;

import com.sharp.modules.notification.NotificationSeverity;
import com.sharp.modules.notification.NotificationType;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String title,
        String message,
        NotificationSeverity severity,
        boolean read,
        String relatedEntityType,
        Long relatedEntityId,
        LocalDateTime createdAt
) {}
