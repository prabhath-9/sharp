package com.sharp.modules.analytics.dto;

import java.time.LocalDateTime;

public record RecentPatient(
        Long id,
        String mrn,
        String fullName,
        String gender,
        LocalDateTime createdAt
) {}
